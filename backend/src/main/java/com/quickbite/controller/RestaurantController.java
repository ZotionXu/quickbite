package com.quickbite.controller;

import com.quickbite.model.RestaurantDto;
import com.quickbite.service.RestaurantService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public List<RestaurantDto> getRestaurants() {
        return restaurantService.getRestaurantsWithMenus();
    }

    @GetMapping("/{restaurantId}")
    public RestaurantDto getRestaurant(@PathVariable long restaurantId) {
        return restaurantService.getRestaurant(restaurantId);
    }
}
