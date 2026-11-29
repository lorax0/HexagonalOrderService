package com.franciszek.shop.adapter.in.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("in-memory")
class OpenApiDocumentationTest {

    @Autowired
    MockMvc mvc;

    @Test
    void describesEveryEndpointWithItsResponses() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Hexagonal Order Service API"))
                .andExpect(response("/api/orders", "post", "201", "application/json"))
                .andExpect(response("/api/orders", "post", "400", "application/problem+json"))
                .andExpect(response("/api/orders", "post", "404", "application/problem+json"))
                .andExpect(response("/api/orders", "post", "409", "application/problem+json"))
                .andExpect(response("/api/orders", "post", "422", "application/problem+json"))
                .andExpect(jsonPath("$.paths['/api/orders'].post.parameters[?(@.name == 'Idempotency-Key')].in")
                        .value("header"))
                .andExpect(response("/api/orders", "get", "200", "application/json"))
                .andExpect(response("/api/orders/{id}", "get", "404", "application/problem+json"))
                .andExpect(response("/api/orders/{id}/pay", "post", "409", "application/problem+json"))
                .andExpect(response("/api/orders/{id}/ship", "post", "409", "application/problem+json"))
                .andExpect(response("/api/orders/{id}/cancel", "post", "409", "application/problem+json"))
                .andExpect(response("/api/products", "get", "200", "application/json"))
                .andExpect(response("/api/products", "post", "201", "application/json"))
                .andExpect(response("/api/products/{id}", "get", "404", "application/problem+json"))
                .andExpect(response("/api/products/{id}/restock", "post", "200", "application/json"))
                .andExpect(response("/api/products", "post", "401", "application/problem+json"))
                .andExpect(response("/api/products/{id}/restock", "post", "403", "application/problem+json"))
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme")
                        .value("basic"))
                .andExpect(jsonPath("$.paths['/api/products'].post.security[0].basicAuth")
                        .exists())
                .andExpect(response("/api/delivery-cost", "post", "200", "application/json"))
                .andExpect(jsonPath("$.components.schemas.OrderRequest.properties.customerName.example")
                        .value("John Smith"));
    }

    @Test
    void servesSwaggerUi() throws Exception {
        mvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("/swagger-ui/index.html")));
    }

    private static ResultMatcher response(String path, String method, String status, String mediaType) {
        return jsonPath("$.paths['%s'].%s.responses['%s'].content['%s']".formatted(path, method, status, mediaType))
                .exists();
    }
}
