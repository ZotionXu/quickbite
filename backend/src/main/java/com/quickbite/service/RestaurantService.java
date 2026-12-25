package com.quickbite.service;

import com.quickbite.model.MenuItemDto;
import com.quickbite.model.MenuItemEntity;
import com.quickbite.model.RestaurantDto;
import com.quickbite.model.RestaurantEntity;
import com.quickbite.repository.MenuItemRepository;
import com.quickbite.repository.RestaurantRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    /**
     * All restaurants with their menus.
     * Two queries in total (restaurants + all menu items), grouped in memory,
     * instead of one menu query per restaurant (the "N+1" problem).
     */
    public List<RestaurantDto> getRestaurantsWithMenus() {
        return withMenus(restaurantRepository.findAll());
    }

    /** Search by restaurant name or dish. The user's text is escaped so % and _ are matched literally. */
    public List<RestaurantDto> search(String query) {
        String escaped = query.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return withMenus(restaurantRepository.search("%" + escaped + "%"));
    }

    private List<RestaurantDto> withMenus(List<RestaurantEntity> restaurants) {
        Map<Long, List<MenuItemDto>> menusByRestaurant = menuItemRepository.findAll().stream()
                .sorted(Comparator.comparing(MenuItemEntity::id))
                .collect(Collectors.groupingBy(MenuItemEntity::restaurantId,
                        Collectors.mapping(MenuItemDto::from, Collectors.toList())));

        return restaurants.stream()
                .sorted(Comparator.comparing(RestaurantEntity::id))
                .map(r -> RestaurantDto.from(r, menusByRestaurant.getOrDefault(r.id(), List.of())))
                .toList();
    }

    public RestaurantDto getRestaurant(long restaurantId) {
        RestaurantEntity restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant " + restaurantId + " not found"));
        List<MenuItemDto> menu = menuItemRepository.findByRestaurantIdOrderById(restaurantId).stream()
                .map(MenuItemDto::from)
                .toList();
        return RestaurantDto.from(restaurant, menu);
    }
}
