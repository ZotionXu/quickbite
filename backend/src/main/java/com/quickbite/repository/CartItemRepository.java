package com.quickbite.repository;

import com.quickbite.model.CartItemEntity;
import com.quickbite.model.CartItemView;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface CartItemRepository extends ListCrudRepository<CartItemEntity, Long> {

    /**
     * Add to cart in one atomic statement: insert the line, or if it already exists add to its quantity.
     * A read-then-write in Java could lose an update when two requests arrive at the same time.
     */
    @Modifying
    @Query("""
            INSERT INTO cart_items (cart_id, menu_item_id, quantity)
            VALUES (:cartId, :menuItemId, :quantity)
            ON CONFLICT (cart_id, menu_item_id)
            DO UPDATE SET quantity = LEAST(cart_items.quantity + EXCLUDED.quantity, 99)
            """)
    void addQuantity(long cartId, long menuItemId, int quantity);

    @Modifying
    @Query("UPDATE cart_items SET quantity = :quantity WHERE cart_id = :cartId AND menu_item_id = :menuItemId")
    int setQuantity(long cartId, long menuItemId, int quantity);

    @Modifying
    @Query("DELETE FROM cart_items WHERE cart_id = :cartId AND menu_item_id = :menuItemId")
    int deleteLine(long cartId, long menuItemId);

    @Modifying
    @Query("DELETE FROM cart_items WHERE cart_id = :cartId")
    void deleteAllInCart(long cartId);

    @Query("""
            SELECT ci.menu_item_id, m.restaurant_id, m.name, m.price, ci.quantity
            FROM cart_items ci
            JOIN menu_items m ON m.id = ci.menu_item_id
            WHERE ci.cart_id = :cartId
            ORDER BY ci.id
            """)
    List<CartItemView> findLines(long cartId);
}
