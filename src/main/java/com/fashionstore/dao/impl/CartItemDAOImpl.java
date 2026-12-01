
package com.fashionstore.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.model.CartItem;
import com.fashionstore.util.DBConnection;

public class CartItemDAOImpl implements CartItemDAO {

    @Override
    public boolean addCartItem(CartItem cartItem) {

        if (cartItem == null
                || cartItem.getUserId() <= 0
                || cartItem.getProductId() <= 0
                || cartItem.getQuantity() <= 0
                || cartItem.getSize() == null
                || cartItem.getColor() == null) {
            return false;
        }

        String selectSql =
                "SELECT cart_item_id, quantity FROM cart_items "
              + "WHERE user_id = ? AND product_id = ? "
              + "AND size <=> ? AND color <=> ? FOR UPDATE";

        String updateSql =
                "UPDATE cart_items SET quantity = ? "
              + "WHERE cart_item_id = ?";

        String insertSql =
                "INSERT INTO cart_items "
              + "(user_id, product_id, quantity, size, color) "
              + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int existingCartItemId = 0;
                int existingQuantity = 0;

                // Check whether the same product selection already exists.
                try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                    ps.setInt(1, cartItem.getUserId());
                    ps.setInt(2, cartItem.getProductId());
                    ps.setString(3, cartItem.getSize());
                    ps.setString(4, cartItem.getColor());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            existingCartItemId =
                                    rs.getInt("cart_item_id");

                            existingQuantity =
                                    rs.getInt("quantity");
                        }
                    }
                }

                if (existingCartItemId > 0) {

                    // Increase the existing item's quantity.
                    try (PreparedStatement ps =
                            con.prepareStatement(updateSql)) {

                        ps.setInt(1,
                                existingQuantity + cartItem.getQuantity());

                        ps.setInt(2, existingCartItemId);

                        ps.executeUpdate();
                    }

                    cartItem.setCartItemId(existingCartItemId);

                } else {

                    // Insert a new cart item.
                    try (PreparedStatement ps =
                            con.prepareStatement(
                                    insertSql,
                                    PreparedStatement.RETURN_GENERATED_KEYS)) {

                        ps.setInt(1, cartItem.getUserId());
                        ps.setInt(2, cartItem.getProductId());
                        ps.setInt(3, cartItem.getQuantity());
                        ps.setString(4, cartItem.getSize());
                        ps.setString(5, cartItem.getColor());

                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {

                            if (rs.next()) {
                                cartItem.setCartItemId(rs.getInt(1));
                            }
                        }
                    }
                }

                con.commit();
                return true;

            } catch (SQLException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateCartItemQuantity(int cartItemId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql =
                "UPDATE cart_items SET quantity = ? "
              + "WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, cartItemId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean removeCartItem(int cartItemId) {

        String sql =
                "DELETE FROM cart_items WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean clearCart(int userId) {

        String sql =
                "DELETE FROM cart_items WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public CartItem getCartItemById(int cartItemId) {

        String sql =
                "SELECT * FROM cart_items WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCartItem(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<CartItem> getCartItemsByUserId(int userId) {

        List<CartItem> items = new ArrayList<>();

        String sql =
                "SELECT * FROM cart_items "
              + "WHERE user_id = ? ORDER BY cart_item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    items.add(mapCartItem(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return items;
    }

    @Override
    public boolean cartItemExists(int userId, int productId,
                                  String size, String color) {

        String sql =
                "SELECT 1 FROM cart_items "
              + "WHERE user_id = ? AND product_id = ? "
              + "AND size <=> ? AND color <=> ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.setString(3, size);
            ps.setString(4, color);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public int getCartItemCount(int userId) {

        String sql =
                "SELECT COUNT(*) FROM cart_items WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public int getTotalQuantity(int userId) {

        String sql =
                "SELECT COALESCE(SUM(quantity), 0) "
              + "FROM cart_items WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    @Override
    public BigDecimal getCartTotal(int userId) {

        String sql =
                "SELECT COALESCE("
              + "SUM(ci.quantity * COALESCE(pv.price, p.price)), 0) "
              + "FROM cart_items ci "
              + "JOIN products p ON ci.product_id = p.product_id "
              + "LEFT JOIN product_variants pv "
              + "ON ci.product_id = pv.product_id "
              + "AND ci.size <=> pv.size "
              + "AND ci.color <=> pv.color "
              + "WHERE ci.user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }

    private CartItem mapCartItem(ResultSet rs) throws SQLException {

        CartItem item = new CartItem();

        item.setCartItemId(rs.getInt("cart_item_id"));
        item.setUserId(rs.getInt("user_id"));
        item.setProductId(rs.getInt("product_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setSize(rs.getString("size"));
        item.setColor(rs.getString("color"));
        item.setCreatedAt(rs.getTimestamp("created_at"));

        return item;
    }
}
