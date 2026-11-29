package com.franciszek.shop.adapter.in.web;

import com.franciszek.shop.application.port.Page;
import com.franciszek.shop.application.port.in.CatalogManagement;
import com.franciszek.shop.application.port.in.DeliveryCostCalculator;
import com.franciszek.shop.application.port.in.OrderLifecycle;
import com.franciszek.shop.application.port.in.OrderPlacement;
import com.franciszek.shop.application.port.in.OrderQueries;
import com.franciszek.shop.application.port.in.ProductQueries;
import com.franciszek.shop.domain.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import({SecurityConfiguration.class, ProblemSecurityHandler.class})
class SecurityTest {

    private static final Product BREAD = Product.create("Bread", new BigDecimal("5.50"), 10);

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
    void catalogCanBeReadWithoutLogin() throws Exception {
        given(productQueries.getProducts()).willReturn(List.of(BREAD));

        mvc.perform(get("/api/products")).andExpect(status().isOk());
    }

    @Test
    void addingProductRequiresLogin() throws Exception {
        mvc.perform(addProduct())
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Basic realm=\"shop\""))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Authentication required"))
                .andExpect(jsonPath("$.instance").value("/api/products"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(addProduct().with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    void restockRequiresAdminRole() throws Exception {
        mvc.perform(post("/api/products/" + BREAD.id() + "/restock")
                        .with(user("customer").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Access denied"));
    }

    @Test
    void adminCanChangeCatalog() throws Exception {
        given(catalogManagement.addProduct(any())).willReturn(BREAD);
        given(catalogManagement.restock(eq(BREAD.id()), anyInt())).willReturn(BREAD.restock(5));

        mvc.perform(addProduct().with(httpBasic("admin", "admin"))).andExpect(status().isCreated());
        mvc.perform(post("/api/products/" + BREAD.id() + "/restock")
                        .with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(15));
    }

    @Test
    void ordersDoNotRequireLogin() throws Exception {
        given(orderQueries.getOrders(any())).willReturn(new Page<>(List.of(), 0, 20, 0));

        mvc.perform(get("/api/orders")).andExpect(status().isOk());
    }

    private static MockHttpServletRequestBuilder addProduct() {
        return post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Bread\",\"unitPrice\":5.50,\"stock\":10}");
    }
}
