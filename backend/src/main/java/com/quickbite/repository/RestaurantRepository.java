package com.quickbite.repository;

import com.quickbite.model.RestaurantEntity;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface RestaurantRepository extends ListCrudRepository<RestaurantEntity, Long> {

    /** Restaurants whose name, or any dish name or description, contains the pattern (case-insensitive). */
    @Query("""
            SELECT DISTINCT r.*
            FROM restaurants r
            LEFT JOIN menu_items m ON m.restaurant_id = r.id
            WHERE r.name ILIKE :pattern ESCAPE '\\'
               OR m.name ILIKE :pattern ESCAPE '\\'
               OR m.description ILIKE :pattern ESCAPE '\\'
            ORDER BY r.id
            """)
    List<RestaurantEntity> search(String pattern);
}
