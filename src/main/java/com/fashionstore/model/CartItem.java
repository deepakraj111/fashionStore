
package com.fashionstore.model;

import java.sql.Timestamp;

public class CartItem {

    private int cartItemId;
    private int userId;
    private int productId;
    private int quantity;
    private String size;
    private String color;
    private Timestamp createdAt;

    public CartItem() {

    }

    public CartItem(int userId, int productId, int quantity,
                    String size, String color) {

        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.size = size;
        this.color = color;
    }

    public int getCartItemId() {
        return cartItemId;
    }

    public void setCartItemId(int cartItemId) {
        this.cartItemId = cartItemId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
