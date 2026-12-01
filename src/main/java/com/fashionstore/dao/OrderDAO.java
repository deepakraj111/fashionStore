
package com.fashionstore.dao;

import java.util.List;

import com.fashionstore.model.Order;

public interface OrderDAO {

    // Place a new order
    boolean placeOrder(Order order);

    // Retrieve order by order ID
    Order getOrderById(int orderId);

    // Retrieve all orders placed by a customer
    List<Order> getOrdersByUserId(int userId);

    // Retrieve all orders
    List<Order> getAllOrders();

    // Update order status
    boolean updateOrderStatus(int orderId, String status);

    // Update payment status
    boolean updatePaymentStatus(int orderId, String paymentStatus);

    // Cancel an order
    boolean cancelOrder(int orderId);

    // Check whether an order exists
    boolean orderExists(int orderId);

    // Count orders placed by a customer
    int getOrderCountByUserId(int userId);

    // Retrieve the latest order of a customer
    Order getLatestOrderByUserId(int userId);

}
