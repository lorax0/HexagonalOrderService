package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.in.DeliveryCostCalculator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

import static com.franciszek.shop.adapter.in.web.ApiDocs.PROBLEM_JSON;

@RestController
@Tag(name = "Delivery", description = "Delivery cost quotes")
public class DeliveryCostController {

    private final DeliveryCostCalculator deliveryCostCalculator;

    public DeliveryCostController(DeliveryCostCalculator deliveryCostCalculator) {
        this.deliveryCostCalculator = deliveryCostCalculator;
    }

    @PostMapping(path = "/api/delivery-cost", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Quote the delivery cost",
            description = "Courier 15.00, parcel locker 10.00, free for a subtotal of 200.00 or more. "
                    + "Prices come from the catalog. Nothing is reserved or stored.")
    @ApiResponse(
            responseCode = "200",
            description = "The delivery cost",
            content = @Content(schema = @Schema(type = "number", example = "15.00")))
    @ApiResponse(
            responseCode = "400",
            description = "Invalid or malformed request body",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "An item refers to an unknown product",
            content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemDetail.class)))
    public BigDecimal calculateDeliveryCost(@Valid @RequestBody DeliveryCostRequest request) {
        return deliveryCostCalculator.calculateDeliveryCost(
                request.items().stream().map(OrderLineRequest::toOrderLine).toList(), request.deliveryMethod());
    }
}
