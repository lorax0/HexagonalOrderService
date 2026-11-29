package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.in.CatalogManagement;
import com.franciszek.shop.application.port.in.DeliveryCostCalculator;
import com.franciszek.shop.application.port.in.IdempotencyKeyReusedException;
import com.franciszek.shop.application.port.in.OrderLifecycle;
import com.franciszek.shop.application.port.in.OrderNotFoundException;
import com.franciszek.shop.application.port.in.OrderPlacement;
import com.franciszek.shop.application.port.in.OrderQueries;
import com.franciszek.shop.application.port.in.ProductNotFoundException;
import com.franciszek.shop.application.port.in.ProductQueries;
import com.franciszek.shop.domain.model.IllegalOrderStateException;
import com.franciszek.shop.domain.model.InsufficientStockException;
import com.franciszek.shop.domain.model.InvalidOrderException;
import com.franciszek.shop.domain.model.InvalidProductException;
import com.franciszek.shop.domain.model.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import({SecurityConfiguration.class, ProblemSecurityHandler.class})
class ApiErrorHandlingTest {

    private static final UUID PRODUCT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final String VALID_ORDER = """
            {"customerName":"John","deliveryMethod":"COURIER",
             "items":[{"productId":"%s","quantity":1}]}
            """.formatted(PRODUCT_ID);

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OrderPlacement orderPlacement;

    @MockitoBean
    OrderQueries orderQueries;

    @MockitoBean
    OrderLifecycle orderLifecycle;

    @MockitoBean
    DeliveryCostCalculator deliveryCostCalculator;

    @MockitoBean
    ProductQueries productQueries;

    @MockitoBean
    CatalogManagement catalogManagement;

    @Test
    void validationErrorsListEveryInvalidField() throws Exception {
        postOrder("""
                {"customerName":" ","deliveryMethod":"COURIER",
                 "items":[{"productId":null,"quantity":0}]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/orders"))
                .andExpect(jsonPath("$.errors.length()").value(3))
                .andExpect(jsonPath("$.errors[0].field").value("customerName"))
                .andExpect(jsonPath("$.errors[0].message").value("Customer name is required."))
                .andExpect(jsonPath("$.errors[1].field").value("items[0].productId"))
                .andExpect(jsonPath("$.errors[2].field").value("items[0].quantity"));
    }

    @Test
    void missingFieldsAreReported() throws Exception {
        postOrder("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field")
                        .value(containsInAnyOrder("customerName", "deliveryMethod", "items")));
    }

    @Test
    void malformedJsonIsBadRequest() throws Exception {
        postOrder("{\"customerName\":")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Malformed request body"))
                .andExpect(jsonPath("$.detail").value(containsString("not valid JSON")));
    }

    @Test
    void unknownDeliveryMethodListsAllowedValues() throws Exception {
        postOrder(VALID_ORDER.replace("COURIER", "DRONE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail")
                        .value("Invalid value for field 'deliveryMethod'. Allowed values: COURIER, PARCEL_LOCKER."));
    }

    @Test
    void wrongTypeInNestedFieldPointsToIt() throws Exception {
        postOrder(VALID_ORDER.replace("\"quantity\":1", "\"quantity\":\"lots\""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid value for field 'items[0].quantity'."));
    }

    @Test
    void invalidIdIsBadRequest() throws Exception {
        mvc.perform(get("/api/orders/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid parameter"))
                .andExpect(jsonPath("$.detail").value("Invalid value for parameter 'id': abc."));
    }

    @Test
    void invalidPagingIsBadRequest() throws Exception {
        mvc.perform(get("/api/orders").param("page", "-1").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("page"))
                .andExpect(jsonPath("$.errors[0].message").value("Page must not be negative."))
                .andExpect(jsonPath("$.errors[1].field").value("size"))
                .andExpect(jsonPath("$.errors[1].message").value("Size must be at most 100."));
    }

    @Test
    void missingOrderIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        given(orderQueries.getOrder(id)).willThrow(new OrderNotFoundException(id));

        mvc.perform(get("/api/orders/" + id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Order not found"))
                .andExpect(jsonPath("$.instance").value("/api/orders/" + id))
                .andExpect(jsonPath("$.detail").value("Order " + id + " was not found."));
    }

    @Test
    void unknownProductIsNotFound() throws Exception {
        given(orderPlacement.placeOrder(any())).willThrow(new ProductNotFoundException(PRODUCT_ID));

        postOrder(VALID_ORDER)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Product not found"))
                .andExpect(jsonPath("$.detail").value("Product " + PRODUCT_ID + " was not found."));
    }

    @Test
    void insufficientStockIsConflictWithDetails() throws Exception {
        given(orderPlacement.placeOrder(any())).willThrow(new InsufficientStockException(PRODUCT_ID, 5, 2));

        postOrder(VALID_ORDER)
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Insufficient stock"))
                .andExpect(jsonPath("$.productId").value(PRODUCT_ID.toString()))
                .andExpect(jsonPath("$.requested").value(5))
                .andExpect(jsonPath("$.available").value(2));
    }

    @Test
    void notAllowedStatusChangeIsConflict() throws Exception {
        UUID id = UUID.randomUUID();
        given(orderLifecycle.ship(id))
                .willThrow(new IllegalOrderStateException(id, OrderStatus.PLACED, OrderStatus.SHIPPED));

        mvc.perform(post("/api/orders/" + id + "/ship"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Status change not allowed"))
                .andExpect(jsonPath("$.currentStatus").value("PLACED"))
                .andExpect(jsonPath("$.targetStatus").value("SHIPPED"));
    }

    @Test
    void tooLongIdempotencyKeyIsBadRequest() throws Exception {
        mvc.perform(post("/api/orders")
                        .header("Idempotency-Key", "x".repeat(101))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_ORDER))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("idempotencyKey"))
                .andExpect(jsonPath("$.errors[0].message").value("Idempotency key must be 1 to 100 characters long."));
    }

    @Test
    void reusedIdempotencyKeyIsUnprocessable() throws Exception {
        given(orderPlacement.placeOrder(any(), eq("key-1"))).willThrow(new IdempotencyKeyReusedException("key-1"));

        mvc.perform(post("/api/orders")
                        .header("Idempotency-Key", "key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_ORDER))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Idempotency key reused"));
    }

    @Test
    void domainRuleViolationIsUnprocessable() throws Exception {
        given(orderPlacement.placeOrder(any())).willThrow(new InvalidOrderException("Rule broken."));

        postOrder(VALID_ORDER)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Invalid order"))
                .andExpect(jsonPath("$.detail").value("Rule broken."));
    }

    @Test
    void productRuleViolationIsUnprocessable() throws Exception {
        given(catalogManagement.restock(any(), anyInt())).willThrow(new InvalidProductException("Stock is too large."));

        mvc.perform(post("/api/products/" + PRODUCT_ID + "/restock")
                        .with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Invalid product"));
    }

    @Test
    void unexpectedErrorDoesNotLeakDetails() throws Exception {
        given(productQueries.getProducts()).willThrow(new IllegalStateException("secret details"));

        mvc.perform(get("/api/products"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("An unexpected server error occurred."))
                .andExpect(content().string(not(containsString("secret"))));
    }

    @Test
    void unsupportedMethodIsProblem() throws Exception {
        mvc.perform(delete("/api/orders"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void unsupportedMediaTypeIsProblem() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void unknownPathIsProblem() throws Exception {
        mvc.perform(get("/api/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.instance").value("/api/nope"))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    private ResultActions postOrder(String body) throws Exception {
        return mvc.perform(
                post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
