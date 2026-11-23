package com.franciszek.shop;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderApiEndToEndTest {

    private static final String ORDER = """
            {"customerName":"John","deliveryMethod":"PARCEL_LOCKER",
             "items":[{"productName":"Bread","quantity":2,"unitPrice":5.50}]}
            """;

    abstract static class EndToEnd {

        @Autowired
        MockMvc mvc;

        @Test
        void placesAndReadsOrder() throws Exception {
            String location = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(ORDER))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.deliveryCost").value(10.00))
                    .andExpect(jsonPath("$.totalPrice").value(21.00))
                    .andReturn().getResponse().getHeader("Location");

            mvc.perform(get(location)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.customerName").value("John"));
        }

        @Test
        void rejectsInvalidRequest() throws Exception {
            mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.errors").isArray());
        }

        @Test
        void unknownOrderIsNotFound() throws Exception {
            mvc.perform(get("/api/orders/00000000-0000-0000-0000-000000000000"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        }

        @Test
        void calculatesDeliveryCost() throws Exception {
            mvc.perform(post("/api/delivery-cost").contentType(MediaType.APPLICATION_JSON).content(ORDER))
                    .andExpect(status().isOk())
                    .andExpect(header().doesNotExist("Location"))
                    .andExpect(jsonPath("$").value(10.00));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    class WithJpaAdapter extends EndToEnd {
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("in-memory")
    class WithInMemoryAdapter extends EndToEnd {
    }
}
