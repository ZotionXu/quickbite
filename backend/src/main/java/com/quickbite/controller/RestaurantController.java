package com.quickbite.controller;

import com.quickbite.model.RestaurantDto;
import com.quickbite.service.RestaurantService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    /** GET /api/restaurants, or GET /api/restaurants?q=noodle to search. */
    @GetMapping
    public List<RestaurantDto> getRestaurants(@RequestParam(required = false) String q) {
        return (q == null || q.isBlank())
                ? restaurantService.getRestaurantsWithMenus()
                : restaurantService.search(q);
    }

    @GetMapping("/{restaurantId}")
    public RestaurantDto getRestaurant(@PathVariable long restaurantId) {
        return restaurantService.getRestaurant(restaurantId);
    }
}
