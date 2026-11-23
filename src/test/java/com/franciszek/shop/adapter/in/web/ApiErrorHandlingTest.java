package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.in.CalculateDeliveryCostUseCase;
import com.franciszek.shop.application.port.in.GetOrdersUseCase;
import com.franciszek.shop.application.port.in.PlaceOrderUseCase;
import com.franciszek.shop.domain.model.InvalidOrderException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
class ApiErrorHandlingTest {

    private static final String VALID_ORDER = """
            {"customerName":"John","deliveryMethod":"COURIER",
             "items":[{"productName":"Bread","quantity":1,"unitPrice":5.50}]}
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PlaceOrderUseCase placeOrderUseCase;

    @MockitoBean
    GetOrdersUseCase getOrdersUseCase;

    @MockitoBean
    CalculateDeliveryCostUseCase calculateDeliveryCostUseCase;

    @Test
    void validationErrorsListEveryInvalidField() throws Exception {
        postOrder("""
                {"customerName":" ","deliveryMethod":"COURIER",
                 "items":[{"productName":"Bread","quantity":0,"unitPrice":5.555}]}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/orders"))
                .andExpect(jsonPath("$.errors.length()").value(3))
                .andExpect(jsonPath("$.errors[0].field").value("customerName"))
                .andExpect(jsonPath("$.errors[0].message").value("Customer name is required."))
                .andExpect(jsonPath("$.errors[1].field").value("items[0].quantity"))
                .andExpect(jsonPath("$.errors[2].field").value("items[0].unitPrice"));
    }

    @Test
    void missingFieldsAreReported() throws Exception {
        postOrder("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[*].field").value(
                        containsInAnyOrder("customerName", "deliveryMethod", "items")));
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
                .andExpect(jsonPath("$.detail").value(
                        "Invalid value for field 'deliveryMethod'. Allowed values: COURIER, PARCEL_LOCKER."));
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
    void missingOrderIsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        given(getOrdersUseCase.getOrder(id)).willReturn(Optional.empty());

        mvc.perform(get("/api/orders/" + id))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Order not found"))
                .andExpect(jsonPath("$.detail").value("Order " + id + " was not found."));
    }

    @Test
    void domainRuleViolationIsUnprocessable() throws Exception {
        given(placeOrderUseCase.placeOrder(any())).willThrow(new InvalidOrderException("Rule broken."));

        postOrder(VALID_ORDER)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Invalid order"))
                .andExpect(jsonPath("$.detail").value("Rule broken."));
    }

    @Test
    void unexpectedErrorDoesNotLeakDetails() throws Exception {
        given(getOrdersUseCase.getOrders()).willThrow(new IllegalStateException("secret details"));

        mvc.perform(get("/api/orders"))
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
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    private ResultActions postOrder(String body) throws Exception {
        return mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
