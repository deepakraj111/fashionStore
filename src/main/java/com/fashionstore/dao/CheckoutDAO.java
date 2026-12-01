
package com.fashionstore.dao;

public interface CheckoutDAO {

    // Place an order for the logged-in customer.
    // Returns the generated order ID on success,
    // or -1 if checkout fails.
    int placeOrder(int userId, String paymentMethod);

}
