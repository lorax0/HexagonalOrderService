package com.franciszek.shop.api;

import com.franciszek.shop.application.port.in.CatalogManagement;
import com.franciszek.shop.application.port.in.CatalogManagement.NewProduct;
import com.franciszek.shop.application.port.in.OrderLine;
import com.franciszek.shop.application.port.in.OrderPlacement;
import com.franciszek.shop.application.port.in.OrderPlacement.NewOrder;
import com.franciszek.shop.application.port.in.ProductQueries;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.InsufficientStockException;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.Product;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
abstract class OrderApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    OrderPlacement orderPlacement;

    @Autowired
    ProductQueries productQueries;

    @Autowired
    CatalogManagement catalogManagement;

    @Test
    void orderLifecycle() throws Exception {
        String bread = addProduct("Bread", "5.50", 10);

        String location = placeOrder(bread, 2, "PARCEL_LOCKER")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.items[0].productName").value("Bread"))
                .andExpect(jsonPath("$.items[0].unitPrice").value(5.50))
                .andExpect(jsonPath("$.deliveryCost").value(10.00))
                .andExpect(jsonPath("$.totalPrice").value(21.00))
                .andReturn()
                .getResponse()
                .getHeader("Location");
        assertStock(bread, 8);

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("John"));
        mvc.perform(post(location + "/pay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
        mvc.perform(post(location + "/ship"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));
        mvc.perform(post(location + "/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.currentStatus").value("SHIPPED"));
        assertStock(bread, 8);
    }

    @Test
    void repeatedRequestWithIdempotencyKeyPlacesOneOrder() throws Exception {
        String bread = addProduct("Bread", "5.50", 10);
        String key = UUID.randomUUID().toString();

        String first = placeOrder(bread, 2, "COURIER", key)
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");
        placeOrder(bread, 2, "COURIER", key)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", first));
        assertStock(bread, 8);

        placeOrder(bread, 3, "COURIER", key)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.title").value("Idempotency key reused"));
        assertStock(bread, 8);
    }

    @Test
    void concurrentRequestsWithTheSameKeyPlaceOneOrder() throws Exception {
        Product bread = catalogManagement.addProduct(new NewProduct("Bread", BigDecimal.ONE, 100));
        NewOrder request = new NewOrder("John", List.of(new OrderLine(bread.id(), 1)), DeliveryMethod.COURIER);
        String key = UUID.randomUUID().toString();
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(10);
        try {
            List<Future<Order>> results = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return orderPlacement.placeOrder(request, key);
                }));
            }
            start.countDown();
            Set<UUID> ids = new HashSet<>();
            for (Future<Order> result : results) {
                ids.add(result.get().id());
            }
            assertThat(ids).hasSize(1);
        } finally {
            pool.shutdownNow();
        }
        assertThat(productQueries.getProduct(bread.id()).stock()).isEqualTo(99);
    }

    @Test
    void cancellingPutsStockBack() throws Exception {
        String milk = addProduct("Milk", "3.99", 3);
        String location = placeOrder(milk, 3, "COURIER")
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");
        assertStock(milk, 0);

        placeOrder(milk, 1, "COURIER")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Insufficient stock"))
                .andExpect(jsonPath("$.available").value(0));

        mvc.perform(post(location + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertStock(milk, 3);
    }

    @Test
    void restocking() throws Exception {
        String coffee = addProduct("Coffee", "89.00", 0);

        mvc.perform(post("/api/products/" + coffee + "/restock")
                        .with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(5));
    }

    @Test
    void unknownProductInOrderIsNotFound() throws Exception {
        placeOrder("00000000-0000-0000-0000-000000000000", 1, "COURIER")
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void quotesDeliveryWithoutReserving() throws Exception {
        String oil = addProduct("Olive oil", "32.50", 10);

        mvc.perform(post("/api/delivery-cost")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(oil, 2, "COURIER")))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Location"))
                .andExpect(jsonPath("$").value(15.00));
        mvc.perform(post("/api/delivery-cost")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(oil, 7, "COURIER")))
                .andExpect(jsonPath("$").value(0.00));
        assertStock(oil, 10);
    }

    @Test
    void listsOrdersInPages() throws Exception {
        String bread = addProduct("Bread", "5.50", 10);
        placeOrder(bread, 1, "COURIER").andExpect(status().isCreated());
        placeOrder(bread, 1, "COURIER").andExpect(status().isCreated());

        String body = mvc.perform(get("/api/orders").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andReturn()
                .getResponse()
                .getContentAsString();
        int total = JsonPath.read(body, "$.totalElements");
        int pages = JsonPath.read(body, "$.totalPages");
        assertThat(total).isGreaterThanOrEqualTo(2);
        assertThat(pages).isEqualTo(total);
    }

    @Test
    void listsProducts() throws Exception {
        String bike = addProduct("Gravel bike", "4999.00", 2);

        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$[?(@.id == '%s')].unitPrice".formatted(bike)).value(4999.00));
    }

    @Test
    void concurrentOrdersNeverOversell() throws Exception {
        Product scarce = catalogManagement.addProduct(new NewProduct("Scarce", BigDecimal.ONE, 5));
        int buyers = 20;
        CountDownLatch start = new CountDownLatch(1);
        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int i = 0; i < buyers; i++) {
            tasks.add(() -> {
                start.await();
                try {
                    orderPlacement.placeOrder(
                            new NewOrder("Buyer", List.of(new OrderLine(scarce.id(), 1)), DeliveryMethod.COURIER));
                    return true;
                } catch (InsufficientStockException e) {
                    return false;
                }
            });
        }

        ExecutorService pool = Executors.newFixedThreadPool(buyers);
        try {
            List<Future<Boolean>> results = tasks.stream().map(pool::submit).toList();
            start.countDown();
            long succeeded = 0;
            for (Future<Boolean> result : results) {
                if (getUnwrapped(result)) {
                    succeeded++;
                }
            }
            assertThat(succeeded).isEqualTo(5);
        } finally {
            pool.shutdownNow();
        }
        assertThat(productQueries.getProduct(scarce.id()).stock()).isZero();
    }

    private static boolean getUnwrapped(Future<Boolean> result) throws Exception {
        try {
            return result.get();
        } catch (ExecutionException e) {
            throw (Exception) e.getCause();
        }
    }

    private String addProduct(String name, String price, int stock) throws Exception {
        String body = mvc.perform(post("/api/products")
                        .with(httpBasic("admin", "admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","unitPrice":%s,"stock":%d}
                                """.formatted(name, price, stock)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private ResultActions placeOrder(String productId, int quantity, String deliveryMethod, String key)
            throws Exception {
        return mvc.perform(post("/api/orders")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderJson(productId, quantity, deliveryMethod)));
    }

    private ResultActions placeOrder(String productId, int quantity, String deliveryMethod) throws Exception {
        return mvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderJson(productId, quantity, deliveryMethod)));
    }

    private static String orderJson(String productId, int quantity, String deliveryMethod) {
        return """
                {"customerName":"John","deliveryMethod":"%s",
                 "items":[{"productId":"%s","quantity":%d}]}
                """.formatted(deliveryMethod, productId, quantity);
    }

    private void assertStock(String productId, int expected) throws Exception {
        mvc.perform(get("/api/products/" + productId))
                .andExpect(jsonPath("$.stock").value(expected));
    }
}
