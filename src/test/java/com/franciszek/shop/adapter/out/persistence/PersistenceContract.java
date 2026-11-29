package com.franciszek.shop.adapter.out.persistence;

import com.franciszek.shop.application.port.Page;
import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.out.DuplicateIdempotencyKeyException;
import com.franciszek.shop.application.port.out.IdempotencyRecord;
import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import com.franciszek.shop.application.port.out.OrderRepository;
import com.franciszek.shop.application.port.out.ProductRepository;
import com.franciszek.shop.application.port.out.TransactionRunner;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.OrderItem;
import com.franciszek.shop.domain.model.OrderStatus;
import com.franciszek.shop.domain.model.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public abstract class PersistenceContract {

    private static final Instant T1 = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant T2 = Instant.parse("2026-01-02T10:00:00Z");

    protected abstract OrderRepository orders();

    protected abstract ProductRepository products();

    protected abstract IdempotencyRecordRepository idempotencyRecords();

    protected abstract TransactionRunner transactions();

    @Test
    void savedIdempotencyRecordCanBeFound() {
        Order order = orders().save(order(T1));
        IdempotencyRecord record = new IdempotencyRecord("key-1", "a".repeat(64), order.id(), T1);

        idempotencyRecords().save(record);

        assertThat(idempotencyRecords().findByKey("key-1")).contains(record);
        assertThat(idempotencyRecords().findByKey("other")).isEmpty();
    }

    @Test
    void idempotencyKeyCanBeSavedOnlyOnce() {
        Order order = orders().save(order(T1));
        idempotencyRecords().save(new IdempotencyRecord("key-1", "a".repeat(64), order.id(), T1));

        assertThatThrownBy(
                        () -> idempotencyRecords().save(new IdempotencyRecord("key-1", "b".repeat(64), order.id(), T2)))
                .isInstanceOf(DuplicateIdempotencyKeyException.class);
        assertThat(idempotencyRecords().findByKey("key-1"))
                .map(IdempotencyRecord::requestHash)
                .contains("a".repeat(64));
    }

    @Test
    void savedProductCanBeReadBack() {
        Product bread = products().save(Product.create("Bread", new BigDecimal("5.50"), 10));

        assertThat(products().findById(bread.id())).contains(bread);
        assertThat(products().findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void saveAllUpdatesExistingProducts() {
        Product bread = products().save(Product.create("Bread", new BigDecimal("5.50"), 10));
        Product milk = products().save(Product.create("Milk", new BigDecimal("3.99"), 5));

        products().saveAll(List.of(bread.reserve(3), milk.restock(1)));

        assertThat(products().findById(bread.id())).map(Product::stock).contains(7);
        assertThat(products().findById(milk.id())).map(Product::stock).contains(6);
    }

    @Test
    void findAllByIdSkipsUnknownIds() {
        Product bread = products().save(Product.create("Bread", new BigDecimal("5.50"), 10));

        assertThat(products().findAllById(List.of(bread.id(), UUID.randomUUID())))
                .containsExactly(bread);
        assertThat(transactions()
                        .inTransaction(() -> products().findAllByIdForUpdate(List.of(bread.id(), UUID.randomUUID()))))
                .containsExactly(bread);
    }

    @Test
    void findAllProductsIsSortedByName() {
        Product milk = products().save(Product.create("Milk", new BigDecimal("3.99"), 5));
        Product bread = products().save(Product.create("Bread", new BigDecimal("5.50"), 10));

        assertThat(products().findAll()).containsExactly(bread, milk);
    }

    @Test
    void savedOrderCanBeReadBackWithAllItemsInOrder() {
        Product bread = products().save(Product.create("Bread", new BigDecimal("5.50"), 10));
        Product milk = products().save(Product.create("Milk", new BigDecimal("3.99"), 5));
        Order order = Order.place(
                "John Smith",
                List.of(OrderItem.of(bread, 2), OrderItem.of(milk, 1)),
                DeliveryMethod.PARCEL_LOCKER,
                new BigDecimal("10.00"),
                T1);

        orders().save(order);

        assertThat(orders().findById(order.id())).contains(order);
        assertThat(orders().findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void savingAgainUpdatesTheStatus() {
        Order order = orders().save(order(T1));

        orders().save(order.pay());

        assertThat(orders().findById(order.id())).map(Order::status).contains(OrderStatus.PAID);
    }

    @Test
    void findByIdForUpdateReturnsTheOrder() {
        Order order = orders().save(order(T1));

        assertThat(transactions().inTransaction(() -> orders().findByIdForUpdate(order.id())))
                .contains(order);
        assertThat(transactions().inTransaction(() -> orders().findByIdForUpdate(UUID.randomUUID())))
                .isEmpty();
    }

    @Test
    void findAllReturnsNewestFirstInPages() {
        Order older = orders().save(order(T1));
        Order newer = orders().save(order(T2));
        Order newest = orders().save(order(T2.plusSeconds(60)));

        Page<Order> first = orders().findAll(new PageQuery(0, 2));
        Page<Order> second = orders().findAll(new PageQuery(1, 2));

        assertThat(first.content()).containsExactly(newest, newer);
        assertThat(first.totalElements()).isEqualTo(3);
        assertThat(first.totalPages()).isEqualTo(2);
        assertThat(second.content()).containsExactly(older);
        assertThat(orders().findAll(new PageQuery(5, 2)).content()).isEmpty();
    }

    @Test
    void ordersWithSameTimestampHaveStableOrder() {
        Order a = orders().save(order(UUID.fromString("00000000-0000-0000-0000-000000000001"), T1));
        Order b = orders().save(order(UUID.fromString("00000000-0000-0000-0000-000000000002"), T1));

        assertThat(orders().findAll(new PageQuery(0, 10)).content()).containsExactly(b, a);
    }

    private Order order(Instant createdAt) {
        return order(UUID.randomUUID(), createdAt);
    }

    private Order order(UUID id, Instant createdAt) {
        Product product = products().save(Product.create("Product", new BigDecimal("1.00"), 100));
        return new Order(
                id,
                "John",
                List.of(OrderItem.of(product, 1)),
                DeliveryMethod.COURIER,
                new BigDecimal("15.00"),
                OrderStatus.PLACED,
                createdAt);
    }
}
