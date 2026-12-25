package com.quickbite;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RestaurantApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void listsAllRestaurantsWithTheirMenus() throws Exception {
        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].name").value("Burger King"))
                .andExpect(jsonPath("$[0].menu_items", hasSize(3)))
                .andExpect(jsonPath("$[0].menu_items[0].price").value(6.39));
    }

    @Test
    void returnsOneRestaurantWithItsMenu() throws Exception {
        mockMvc.perform(get("/api/restaurants/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sushi Ota"))
                .andExpect(jsonPath("$.menu_items[*].name")
                        .value(org.hamcrest.Matchers.contains("Salmon Nigiri", "Spicy Tuna Roll", "Miso Soup")));
    }

    @Test
    void unknownRestaurantGives404() throws Exception {
        mockMvc.perform(get("/api/restaurants/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Restaurant 999 not found"));
    }

    @Test
    void searchFindsRestaurantsByNameOrDish() throws Exception {
        mockMvc.perform(get("/api/restaurants").param("q", "sushi"))
                .andExpect(jsonPath("$[*].name").value(org.hamcrest.Matchers.contains("Sushi Ota")));
        mockMvc.perform(get("/api/restaurants").param("q", "PORK")) // dish names, any case
                .andExpect(jsonPath("$[*].name").value(org.hamcrest.Matchers.contains("Taco Express", "Noodle House")));
        mockMvc.perform(get("/api/restaurants").param("q", "%"))   // % is a literal, not "match everything"
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
