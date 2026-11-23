package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.in.GetOrdersUseCase;
import com.franciszek.shop.application.port.in.PlaceOrderUseCase.PlaceOrderCommand;
import com.franciszek.shop.application.port.in.PlaceOrderUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final GetOrdersUseCase getOrdersUseCase;

    public OrderController(PlaceOrderUseCase placeOrderUseCase, GetOrdersUseCase getOrdersUseCase) {
        this.placeOrderUseCase = placeOrderUseCase;
        this.getOrdersUseCase = getOrdersUseCase;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody CreateOrderRequest request) {
        PlaceOrderCommand command = new PlaceOrderCommand(
                request.customerName(),
                request.items().stream().map(OrderItemRequest::toDomain).toList(),
                request.deliveryMethod());
        OrderResponse response = OrderResponse.fromDomain(placeOrderUseCase.placeOrder(command));
        return ResponseEntity.created(URI.create("/api/orders/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id) {
        return getOrdersUseCase.getOrder(id)
                .map(OrderResponse::fromDomain)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @GetMapping
    public List<OrderResponse> getOrders() {
        return getOrdersUseCase.getOrders().stream().map(OrderResponse::fromDomain).toList();
    }
}
