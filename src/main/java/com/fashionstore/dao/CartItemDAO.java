
package com.fashionstore.dao;

import java.math.BigDecimal;
import java.util.List;

import com.fashionstore.model.CartItem;

public interface CartItemDAO {

    // Add an item to the customer's cart
    boolean addCartItem(CartItem cartItem);

    // Update the quantity of a cart item
    boolean updateCartItemQuantity(int cartItemId, int quantity);

    // Remove an item from the cart
    boolean removeCartItem(int cartItemId);

    // Remove all items belonging to a customer
    boolean clearCart(int userId);

    // Retrieve a cart item by ID
    CartItem getCartItemById(int cartItemId);

    // Retrieve all cart items belonging to a customer
    List<CartItem> getCartItemsByUserId(int userId);

    // Check whether the same product, size and colour exist in the cart
    boolean cartItemExists(int userId, int productId,
                           String size, String color);

    // Count different cart items
    int getCartItemCount(int userId);

    // Calculate total quantity of products in the cart
    int getTotalQuantity(int userId);

    // Calculate the total price of the cart
    BigDecimal getCartTotal(int userId);
}
