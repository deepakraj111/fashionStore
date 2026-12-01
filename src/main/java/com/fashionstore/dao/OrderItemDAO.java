
package com.fashionstore.dao;

import java.math.BigDecimal;
import java.util.List;

import com.fashionstore.model.OrderItem;

public interface OrderItemDAO {

    // Add an item to an existing order
    boolean addOrderItem(OrderItem orderItem);

    // Add multiple items to an order
    boolean addOrderItems(List<OrderItem> orderItems);

    // Retrieve an order item by ID
    OrderItem getOrderItemById(int orderItemId);

    // Retrieve all items belonging to an order
    List<OrderItem> getOrderItemsByOrderId(int orderId);

    // Update order item quantity
    boolean updateOrderItemQuantity(int orderItemId, int quantity);

    // Delete an order item
    boolean deleteOrderItem(int orderItemId);

    // Delete all items belonging to an order
    boolean deleteOrderItemsByOrderId(int orderId);

    // Count different items in an order
    int getOrderItemCount(int orderId);

    // Calculate total quantity of products in an order
    int getTotalQuantityByOrderId(int orderId);

    // Calculate total amount of order items
    BigDecimal getOrderItemsTotal(int orderId);

}
