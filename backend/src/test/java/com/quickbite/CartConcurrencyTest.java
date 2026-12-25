package com.quickbite;

import com.quickbite.security.QuickBiteUser;
import com.quickbite.service.CartService;
import com.quickbite.service.CustomerService;
import com.quickbite.service.EmptyCartException;
import com.quickbite.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fires many requests at the same time against the real database
 * to check that nothing is lost or done twice.
 */
@SpringBootTest
@ActiveProfiles("test")
class CartConcurrencyTest {

    @Autowired
    CustomerService customerService;
    @Autowired
    CartService cartService;
    @Autowired
    OrderService orderService;
    @Autowired
    JdbcClient jdbc;

    /** Runs the task on many threads that all start at the same moment. */
    private <T> List<Future<T>> runAtOnce(int threads, Callable<T> task) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<T>> results = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            results.add(pool.submit(() -> {
                start.await();
                return task.call();
            }));
        }
        start.countDown();
        pool.shutdown();
        return results;
    }

    @Test
    void twentySimultaneousAddsAreAllCounted() throws Exception {
        QuickBiteUser me = TestUsers.newCustomer(customerService);

        for (Future<?> f : runAtOnce(20, () -> cartService.addItem(me.getCustomerId(), 1, 1))) {
            f.get();
        }

        assertThat(cartService.getCart(me.getCustomerId()).items().get(0).quantity()).isEqualTo(20);
    }

    @Test
    void tenSimultaneousCheckoutsMakeExactlyOneOrder() throws Exception {
        QuickBiteUser me = TestUsers.newCustomer(customerService);
        cartService.addItem(me.getCustomerId(), 1, 2);
        cartService.addItem(me.getCustomerId(), 3, 1);

        AtomicInteger rejected = new AtomicInteger();
        for (Future<?> f : runAtOnce(10, () -> {
            try {
                return orderService.checkout(me.getCustomerId());
            } catch (EmptyCartException e) {
                rejected.incrementAndGet();
                return null;
            }
        })) {
            f.get();
        }

        Integer orders = jdbc.sql("SELECT count(*) FROM orders WHERE customer_id = ?")
                .param(me.getCustomerId()).query(Integer.class).single();
        assertThat(orders).isEqualTo(1);
        assertThat(rejected.get()).isEqualTo(9);
        assertThat(orderService.getOrders(me.getCustomerId()).get(0).totalPrice()).isEqualByComparingTo("15.77");
    }
}
