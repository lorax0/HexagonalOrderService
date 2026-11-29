package com.franciszek.shop.application.service;

import com.franciszek.shop.application.port.in.IdempotencyKeyReusedException;
import com.franciszek.shop.application.port.in.OrderLine;
import com.franciszek.shop.application.port.in.OrderPlacement;
import com.franciszek.shop.application.port.out.DuplicateIdempotencyKeyException;
import com.franciszek.shop.application.port.out.IdempotencyRecord;
import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import com.franciszek.shop.application.port.out.OrderEventPublisher;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.application.port.out.TransactionRunner;
import com.franciszek.shop.domain.event.OrderEvent.OrderPlaced;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;
import com.franciszek.shop.domain.model.Product;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class OrderPlacementService implements OrderPlacement {

    private final DeliveryCostPolicy deliveryCostPolicy;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final IdempotencyRecordRepository idempotencyRecords;
    private final TransactionRunner transactionRunner;
    private final OrderEventPublisher eventPublisher;
    private final Clock clock;

    public OrderPlacementService(
            DeliveryCostPolicy deliveryCostPolicy,
            OrderRepository orderRepository,
            ProductRepository productRepository,
            IdempotencyRecordRepository idempotencyRecords,
            TransactionRunner transactionRunner,
            OrderEventPublisher eventPublisher,
            Clock clock) {
        this.deliveryCostPolicy = deliveryCostPolicy;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.idempotencyRecords = idempotencyRecords;
        this.transactionRunner = transactionRunner;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    public Order placeOrder(NewOrder newOrder) {
        Order order = transactionRunner.inTransaction(() -> place(newOrder));
        publishPlaced(order);
        return order;
    }

    @Override
    public Order placeOrder(NewOrder newOrder, String idempotencyKey) {
        Objects.requireNonNull(idempotencyKey, "Idempotency key is required.");
        String requestHash = requestHash(newOrder);
        Placement placement;
        try {
            placement = transactionRunner.inTransaction(() -> idempotencyRecords
                    .findByKey(idempotencyKey)
                    .map(existing -> new Placement(replay(existing, requestHash), false))
                    .orElseGet(() -> {
                        Order order = place(newOrder);
                        idempotencyRecords.save(
                                new IdempotencyRecord(idempotencyKey, requestHash, order.id(), clock.instant()));
                        return new Placement(order, true);
                    }));
        } catch (DuplicateIdempotencyKeyException e) {
            placement = transactionRunner.inTransaction(() -> new Placement(
                    replay(idempotencyRecords.findByKey(idempotencyKey).orElseThrow(), requestHash), false));
        }
        if (placement.created()) {
            publishPlaced(placement.order());
        }
        return placement.order();
    }

    private Order place(NewOrder newOrder) {
        OrderLines lines = OrderLines.of(newOrder.lines());
        Map<UUID, Product> products = lines.index(productRepository.findAllByIdForUpdate(lines.productIds()));
        List<Product> reserved = lines.productIds().stream()
                .map(id -> products.get(id).reserve(lines.quantityOf(id)))
                .toList();
        List<OrderItem> items = lines.toItems(products);
        BigDecimal deliveryCost = deliveryCostPolicy.calculate(items, newOrder.deliveryMethod());
        Order placed =
                Order.place(newOrder.customerName(), items, newOrder.deliveryMethod(), deliveryCost, clock.instant());

        productRepository.saveAll(reserved);
        return orderRepository.save(placed);
    }

    private Order replay(IdempotencyRecord record, String requestHash) {
        if (!record.requestHash().equals(requestHash)) {
            throw new IdempotencyKeyReusedException(record.key());
        }
        return orderRepository.findById(record.orderId()).orElseThrow();
    }

    private void publishPlaced(Order order) {
        eventPublisher.publish(new OrderPlaced(order.id(), order.totalPrice(), clock.instant()));
    }

    static String requestHash(NewOrder newOrder) {
        StringBuilder canonical =
                new StringBuilder().append(newOrder.customerName()).append('|').append(newOrder.deliveryMethod());
        if (newOrder.lines() != null) {
            for (OrderLine line : newOrder.lines()) {
                canonical.append('|').append(line == null ? null : line.productId() + ":" + line.quantity());
            }
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private record Placement(Order order, boolean created) {}
}
