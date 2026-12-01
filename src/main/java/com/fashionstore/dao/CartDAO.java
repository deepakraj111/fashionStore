
package com.fashionstore.dao;

import com.fashionstore.model.Cart;

public interface CartDAO {

    // Create a new cart for a customer
    boolean createCart(Cart cart);

    // Retrieve cart by cart ID
    Cart getCartById(int cartId);

    // Retrieve cart by customer ID
    Cart getCartByUserId(int userId);

    // Check whether customer already has a cart
    boolean cartExists(int userId);

    // Delete cart by cart ID
    boolean deleteCart(int cartId);

    // Delete cart belonging to a customer
    boolean deleteCartByUserId(int userId);

}
