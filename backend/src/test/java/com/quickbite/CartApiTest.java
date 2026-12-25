package com.quickbite;

import com.quickbite.security.QuickBiteUser;
import com.quickbite.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CartApiTest {

    // seed data: menu item 1 = Whopper $6.39, 3 = Onion Rings $2.99
    static final long WHOPPER = 1, ONION_RINGS = 3;

    @Autowired
    MockMvc mockMvc;
    @Autowired
    CustomerService customerService;
    @Autowired
    JdbcClient jdbc;

    QuickBiteUser me;

    @BeforeEach
    void newCustomer() {
        me = TestUsers.newCustomer(customerService);
    }

    private ResultActions add(long menuItemId, int quantity) throws Exception {
        return mockMvc.perform(post("/api/cart/items").with(user(me))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"menu_item_id\": %d, \"quantity\": %d}".formatted(menuItemId, quantity)));
    }

    @Test
    void addingTheSameItemTwiceAddsUpAndTotalIsExact() throws Exception {
        add(WHOPPER, 1).andExpect(status().isOk());
        add(WHOPPER, 1).andExpect(status().isOk());
        add(ONION_RINGS, 1)
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].line_total").value(12.78))
                .andExpect(jsonPath("$.total_price").value(15.77)); // 6.39 * 2 + 2.99, no floating-point error
    }

    @Test
    void changeQuantityAndRemoveWithZero() throws Exception {
        add(WHOPPER, 1);
        add(ONION_RINGS, 1);
        mockMvc.perform(patch("/api/cart/items/" + WHOPPER).with(user(me))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\": 3}"))
                .andExpect(jsonPath("$.total_price").value(22.16));
        mockMvc.perform(patch("/api/cart/items/" + ONION_RINGS).with(user(me))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\": 0}"))
                .andExpect(jsonPath("$.items", hasSize(1)));
        mockMvc.perform(delete("/api/cart").with(user(me)))
                .andExpect(jsonPath("$.items", hasSize(0)))
                .andExpect(jsonPath("$.total_price").value(0));
    }

    @Test
    void unknownMenuItemGives404AndBadQuantityGives400() throws Exception {
        add(999, 1).andExpect(status().isNotFound());
        add(WHOPPER, 0).andExpect(status().isBadRequest());
    }

    @Test
    void checkoutCreatesOrderEmptiesCartAndKeepsOldPrice() throws Exception {
        add(WHOPPER, 2);
        add(ONION_RINGS, 1);

        mockMvc.perform(post("/api/cart/checkout").with(user(me)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total_price").value(15.77))
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/api/cart").with(user(me)))
                .andExpect(jsonPath("$.items", hasSize(0)));

        // the restaurant raises the price later: the old order must not change
        jdbc.sql("UPDATE menu_items SET price = 9.99 WHERE id = ?").param(ONION_RINGS).update();
        try {
            mockMvc.perform(get("/api/orders").with(user(me)))
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].items[1].price").value(2.99))
                    .andExpect(jsonPath("$[0].total_price").value(15.77));
        } finally {
            jdbc.sql("UPDATE menu_items SET price = 2.99 WHERE id = ?").param(ONION_RINGS).update();
        }
    }

    @Test
    void checkoutWithEmptyCartGives400() throws Exception {
        mockMvc.perform(post("/api/cart/checkout").with(user(me)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Cart is empty"));
    }

    @Test
    void cartNeedsLogin() throws Exception {
        mockMvc.perform(get("/api/cart")).andExpect(status().isUnauthorized());
    }
}
