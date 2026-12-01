
package com.fashionstore.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.CheckoutDAO;
import com.fashionstore.util.DBConnection;

public class CheckoutDAOImpl implements CheckoutDAO {

    @Override
    public int placeOrder(int userId, String paymentMethod) {

        if (userId <= 0 || paymentMethod == null
                || paymentMethod.trim().isEmpty()) {
            return -1;
        }

        String userSql =
                "SELECT address_line1, address_line2, city, state, postal_code "
              + "FROM users WHERE user_id = ?";

        String cartSql =
                "SELECT product_id, quantity, size, color "
              + "FROM cart_items WHERE user_id = ? FOR UPDATE";

        String variantSql =
                "SELECT pv.variant_id, pv.stock_quantity, "
              + "COALESCE(pv.price, p.price) AS final_price, "
              + "p.product_name "
              + "FROM product_variants pv "
              + "JOIN products p ON pv.product_id = p.product_id "
              + "WHERE pv.product_id = ? "
              + "AND pv.size <=> ? AND pv.color <=> ? FOR UPDATE";

        String orderSql =
                "INSERT INTO orders "
              + "(user_id, total_amount, order_status, payment_method, "
              + "payment_status, delivery_address, delivery_city, "
              + "delivery_state, delivery_postal_code) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String orderItemSql =
                "INSERT INTO order_items "
              + "(order_id, product_id, product_name, quantity, "
              + "size, color, price) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String stockSql =
                "UPDATE product_variants "
              + "SET stock_quantity = stock_quantity - ? "
              + "WHERE variant_id = ? AND stock_quantity >= ?";

        String clearCartSql =
                "DELETE FROM cart_items WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // 1. Retrieve customer delivery address

                String addressLine1;
                String addressLine2;
                String city;
                String state;
                String postalCode;

                try (PreparedStatement ps =
                             con.prepareStatement(userSql)) {

                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Customer not found.");
                        }

                        addressLine1 = rs.getString("address_line1");
                        addressLine2 = rs.getString("address_line2");
                        city = rs.getString("city");
                        state = rs.getString("state");
                        postalCode = rs.getString("postal_code");
                    }
                }

                if (addressLine1 == null || addressLine1.trim().isEmpty()) {
                    throw new SQLException("Delivery address is missing.");
                }

                String deliveryAddress = addressLine1;

                if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
                    deliveryAddress += ", " + addressLine2;
                }

                // 2. Retrieve customer's cart items

                List<CheckoutItem> checkoutItems = new ArrayList<>();

                BigDecimal totalAmount = BigDecimal.ZERO;

                try (PreparedStatement cartPs =
                             con.prepareStatement(cartSql);
                     PreparedStatement variantPs =
                             con.prepareStatement(variantSql)) {

                    cartPs.setInt(1, userId);

                    try (ResultSet cartRs = cartPs.executeQuery()) {

                        while (cartRs.next()) {

                            int productId = cartRs.getInt("product_id");
                            int quantity = cartRs.getInt("quantity");
                            String size = cartRs.getString("size");
                            String color = cartRs.getString("color");

                            if (quantity <= 0) {
                                throw new SQLException(
                                        "Invalid cart quantity.");
                            }

                            // 3. Verify variant and available stock

                            variantPs.setInt(1, productId);
                            variantPs.setString(2, size);
                            variantPs.setString(3, color);

                            try (ResultSet variantRs =
                                         variantPs.executeQuery()) {

                                if (!variantRs.next()) {
                                    throw new SQLException(
                                            "Selected product variant is unavailable.");
                                }

                                int variantId =
                                        variantRs.getInt("variant_id");

                                int availableStock =
                                        variantRs.getInt("stock_quantity");

                                BigDecimal price =
                                        variantRs.getBigDecimal("final_price");

                                String productName =
                                        variantRs.getString("product_name");

                                if (availableStock < quantity) {
                                    throw new SQLException(
                                            "Insufficient stock for "
                                            + productName);
                                }

                                if (price == null) {
                                    throw new SQLException(
                                            "Product price is unavailable.");
                                }

                                CheckoutItem item = new CheckoutItem();

                                item.productId = productId;
                                item.variantId = variantId;
                                item.productName = productName;
                                item.quantity = quantity;
                                item.size = size;
                                item.color = color;
                                item.price = price;

                                checkoutItems.add(item);

                                totalAmount = totalAmount.add(
                                        price.multiply(
                                                BigDecimal.valueOf(quantity)));
                            }
                        }
                    }
                }

                if (checkoutItems.isEmpty()) {
                    throw new SQLException("Your cart is empty.");
                }

                // 4. Create the order

                int orderId;

                try (PreparedStatement orderPs =
                             con.prepareStatement(
                                     orderSql,
                                     PreparedStatement.RETURN_GENERATED_KEYS)) {

                    orderPs.setInt(1, userId);
                    orderPs.setBigDecimal(2, totalAmount);
                    orderPs.setString(3, "PLACED");
                    orderPs.setString(4, paymentMethod);
                    orderPs.setString(5, "PENDING");
                    orderPs.setString(6, deliveryAddress);
                    orderPs.setString(7, city);
                    orderPs.setString(8, state);
                    orderPs.setString(9, postalCode);

                    if (orderPs.executeUpdate() == 0) {
                        throw new SQLException("Order creation failed.");
                    }

                    try (ResultSet keys = orderPs.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Unable to retrieve order ID.");
                        }

                        orderId = keys.getInt(1);
                    }
                }

                // 5. Insert order items and reduce stock

                try (PreparedStatement itemPs =
                             con.prepareStatement(orderItemSql);
                     PreparedStatement stockPs =
                             con.prepareStatement(stockSql)) {

                    for (CheckoutItem item : checkoutItems) {

                        itemPs.setInt(1, orderId);
                        itemPs.setInt(2, item.productId);
                        itemPs.setString(3, item.productName);
                        itemPs.setInt(4, item.quantity);
                        itemPs.setString(5, item.size);
                        itemPs.setString(6, item.color);
                        itemPs.setBigDecimal(7, item.price);

                        if (itemPs.executeUpdate() == 0) {
                            throw new SQLException(
                                    "Unable to save order item.");
                        }

                        stockPs.setInt(1, item.quantity);
                        stockPs.setInt(2, item.variantId);
                        stockPs.setInt(3, item.quantity);

                        if (stockPs.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Unable to update product stock.");
                        }
                    }
                }

                // 6. Clear customer's cart

                try (PreparedStatement clearPs =
                             con.prepareStatement(clearCartSql)) {

                    clearPs.setInt(1, userId);
                    clearPs.executeUpdate();
                }

                // 7. Commit the complete checkout

                con.commit();

                return orderId;

            } catch (Exception e) {

                con.rollback();
                e.printStackTrace();

                return -1;
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return -1;
        }
    }

    // Internal data holder for checkout processing

    private static class CheckoutItem {

        private int productId;
        private int variantId;
        private String productName;
        private int quantity;
        private String size;
        private String color;
        private BigDecimal price;
    }
}
