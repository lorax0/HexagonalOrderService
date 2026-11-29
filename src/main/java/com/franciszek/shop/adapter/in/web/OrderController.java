package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.in.OrderLifecycle;
import com.franciszek.shop.application.port.in.OrderPlacement;
import com.franciszek.shop.application.port.in.OrderPlacement.NewOrder;
import com.franciszek.shop.application.port.in.OrderQueries;
import com.franciszek.shop.domain.model.Order;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

import static com.franciszek.shop.adapter.in.web.ApiDocs.PROBLEM_JSON;

@RestController
@RequestMapping(path = "/api/orders", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Orders", description = "Place orders and move them through their lifecycle")
public class OrderController {

    static final String IDEMPOTENCY_KEY = "Idempotency-Key";

    private final OrderPlacement orderPlacement;
    private final OrderQueries orderQueries;
    private final OrderLifecycle orderLifecycle;

    public OrderController(OrderPlacement orderPlacement, OrderQueries orderQueries, OrderLifecycle orderLifecycle) {
        this.orderPlacement = orderPlacement;
        this.orderQueries = orderQueries;
        this.orderLifecycle = orderLifecycle;
    }

    @PostMapping
    @Operation(
            summary = "Place an order",
            description = "Reserves stock for every item. Names and prices come from the catalog; "
                    + "the delivery cost is calculated by the server.")
    @ApiResponse(
            responseCode = "201",
            description = "Order placed",
            headers = @Header(name = "Location", description = "URL of the new order"))
    @ApiResponse(
            responseCode = "400",
            description = "Invalid or malformed request body",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "An item refers to an unknown product",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Not enough stock",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "422",
            description = "The idempotency key was already used for a different order",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<OrderResponse> placeOrder(
            @Parameter(
                            description = "Optional. Repeating a request with the same key and body returns the "
                                    + "order created by the first request instead of placing a new one.")
                    @RequestHeader(name = IDEMPOTENCY_KEY, required = false)
                    @Size(min = 1, max = 100, message = "Idempotency key must be 1 to 100 characters long.")
                    String idempotencyKey,
            @Valid @RequestBody OrderRequest request) {
        NewOrder command = new NewOrder(
                request.customerName(),
                request.items().stream().map(OrderLineRequest::toOrderLine).toList(),
                request.deliveryMethod());
        Order order = idempotencyKey == null
                ? orderPlacement.placeOrder(command)
                : orderPlacement.placeOrder(command, idempotencyKey);
        OrderResponse response = OrderResponse.fromDomain(order);
        return ResponseEntity.created(URI.create("/api/orders/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an order")
    @ApiResponse(responseCode = "200", description = "The order")
    @ApiResponse(
            responseCode = "404",
            description = "No order with this id",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public OrderResponse getOrder(@Parameter(description = "Order id") @PathVariable UUID id) {
        return OrderResponse.fromDomain(orderQueries.getOrder(id));
    }

    @GetMapping
    @Operation(summary = "List orders", description = "Newest first, one page at a time.")
    @ApiResponse(responseCode = "200", description = "A page of orders")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid page or size",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public PageResponse<OrderResponse> getOrders(
            @Parameter(description = "Zero-based page number")
                    @RequestParam(defaultValue = "0")
                    @Min(value = 0, message = "Page must not be negative.")
                    int page,
            @Parameter(description = "Page size, 1 to " + PageQuery.MAX_SIZE)
                    @RequestParam(defaultValue = "20")
                    @Min(value = 1, message = "Size must be at least 1.")
                    @Max(value = PageQuery.MAX_SIZE, message = "Size must be at most 100.")
                    int size) {
        return PageResponse.fromDomain(orderQueries.getOrders(new PageQuery(page, size)), OrderResponse::fromDomain);
    }

    @PostMapping("/{id}/pay")
    @Operation(summary = "Mark an order as paid", description = "Allowed from PLACED.")
    @ApiResponse(responseCode = "200", description = "The paid order")
    @ApiResponse(
            responseCode = "404",
            description = "No order with this id",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Not allowed from the current status",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public OrderResponse pay(@PathVariable UUID id) {
        return OrderResponse.fromDomain(orderLifecycle.pay(id));
    }

    @PostMapping("/{id}/ship")
    @Operation(summary = "Mark an order as shipped", description = "Allowed from PAID.")
    @ApiResponse(responseCode = "200", description = "The shipped order")
    @ApiResponse(
            responseCode = "404",
            description = "No order with this id",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Not allowed from the current status",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public OrderResponse ship(@PathVariable UUID id) {
        return OrderResponse.fromDomain(orderLifecycle.ship(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order", description = "Allowed from PLACED and PAID. The items go back in stock.")
    @ApiResponse(responseCode = "200", description = "The cancelled order")
    @ApiResponse(
            responseCode = "404",
            description = "No order with this id",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Not allowed from the current status",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public OrderResponse cancel(@PathVariable UUID id) {
        return OrderResponse.fromDomain(orderLifecycle.cancel(id));
    }
}
