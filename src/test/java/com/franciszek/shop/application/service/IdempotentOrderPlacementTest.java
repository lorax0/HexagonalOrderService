package com.franciszek.shop.application.service;

import com.franciszek.shop.adapter.out.persistence.inmemory.InMemoryIdempotencyRecordRepositoryAdapter;
import com.franciszek.shop.application.port.PageQuery;
import com.franciszek.shop.application.port.in.IdempotencyKeyReusedException;
import com.franciszek.shop.application.port.in.OrderPlacement.NewOrder;
import com.franciszek.shop.application.port.out.DuplicateIdempotencyKeyException;
import com.franciszek.shop.application.port.out.IdempotencyRecord;
import com.franciszek.shop.application.port.out.IdempotencyRecordRepository;
import com.franciszek.shop.domain.model.DeliveryMethod;
import com.franciszek.shop.domain.model.InsufficientStockException;
import com.franciszek.shop.domain.model.Order;
import com.franciszek.shop.domain.model.Product;
import com.franciszek.shop.domain.policy.DeliveryCostPolicy;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdempotentOrderPlacementTest extends ServiceTestFixture {

    private final Product bread = product("Bread", "5.50", 10);

    @Test
    void repeatedRequestReturnsTheSameOrder() {
        NewOrder request = order("John", 2);

        Order first = orderPlacement.placeOrder(request, "key-1");
        Order second = orderPlacement.placeOrder(request, "key-1");

        assertThat(second).isEqualTo(first);
        assertThat(stockOf(bread)).isEqualTo(8);
        assertThat(orders.findAll(new PageQuery(0, 10)).content()).hasSize(1);
        assertThat(events.published).hasSize(1);
    }

    @Test
    void sameKeyWithDifferentRequestIsRejected() {
        orderPlacement.placeOrder(order("John", 2), "key-1");

        assertThatThrownBy(() -> orderPlacement.placeOrder(order("John", 3), "key-1"))
                .isInstanceOf(IdempotencyKeyReusedException.class)
                .hasMessageContaining("key-1");
        assertThat(stockOf(bread)).isEqualTo(8);
    }

    @Test
    void differentKeysPlaceDifferentOrders() {
        Order first = orderPlacement.placeOrder(order("John", 1), "key-1");
        Order second = orderPlacement.placeOrder(order("John", 1), "key-2");

        assertThat(second.id()).isNotEqualTo(first.id());
        assertThat(stockOf(bread)).isEqualTo(8);
    }

    @Test
    void failedRequestDoesNotUseUpTheKey() {
        assertThatThrownBy(() -> orderPlacement.placeOrder(order("John", 11), "key-1"))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(idempotencyRecords.findByKey("key-1")).isEmpty();

        products.save(products.findById(bread.id()).orElseThrow().restock(5));

        assertThat(orderPlacement.placeOrder(order("John", 11), "key-1").items())
                .singleElement()
                .satisfies(item -> assertThat(item.quantity()).isEqualTo(11));
    }

    @Test
    void requestThatLosesTheRaceGetsTheWinnersOrder() {
        Order winner = orderPlacement.placeOrder(order("John", 1));
        String hash = OrderPlacementService.requestHash(order("John", 1));
        RacingRepository racing = new RacingRepository(new IdempotencyRecord("key-1", hash, winner.id(), NOW));
        OrderPlacementService service = new OrderPlacementService(
                new DeliveryCostPolicy(), orders, products, racing, transactions, events, clock);
        events.published.clear();

        Order result = service.placeOrder(order("John", 1), "key-1");

        assertThat(result).isEqualTo(winner);
        assertThat(events.published).isEmpty();
    }

    @Test
    void hashDependsOnEveryField() {
        String base = OrderPlacementService.requestHash(order("John", 1));

        assertThat(OrderPlacementService.requestHash(order("John", 1))).isEqualTo(base);
        assertThat(OrderPlacementService.requestHash(order("Jane", 1))).isNotEqualTo(base);
        assertThat(OrderPlacementService.requestHash(order("John", 2))).isNotEqualTo(base);
        assertThat(OrderPlacementService.requestHash(
                        new NewOrder("John", List.of(line(bread, 1)), DeliveryMethod.PARCEL_LOCKER)))
                .isNotEqualTo(base)
                .hasSize(64);
    }

    private NewOrder order(String customer, int quantity) {
        return new NewOrder(customer, List.of(line(bread, quantity)), DeliveryMethod.COURIER);
    }

    private static final class RacingRepository implements IdempotencyRecordRepository {

        private final InMemoryIdempotencyRecordRepositoryAdapter delegate =
                new InMemoryIdempotencyRecordRepositoryAdapter();
        private final IdempotencyRecord winner;

        RacingRepository(IdempotencyRecord winner) {
            this.winner = winner;
        }

        @Override
        public Optional<IdempotencyRecord> findByKey(String key) {
            return delegate.findByKey(key);
        }

        @Override
        public void save(IdempotencyRecord record) {
            delegate.save(winner);
            throw new DuplicateIdempotencyKeyException(record.key());
        }
    }
}
