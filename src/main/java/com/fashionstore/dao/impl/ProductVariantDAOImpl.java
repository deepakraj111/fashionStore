
package com.fashionstore.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.ProductVariantDAO;
import com.fashionstore.model.ProductVariant;
import com.fashionstore.util.DBConnection;

public class ProductVariantDAOImpl implements ProductVariantDAO {

    @Override
    public boolean addVariant(ProductVariant variant) {

        String sql = "INSERT INTO product_variants "
                   + "(product_id, size, color, stock_quantity, price) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variant.getProductId());
            ps.setString(2, variant.getSize());
            ps.setString(3, variant.getColor());
            ps.setInt(4, variant.getStockQuantity());
            ps.setBigDecimal(5, variant.getPrice());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateVariant(ProductVariant variant) {

        String sql = "UPDATE product_variants SET size = ?, color = ?, "
                   + "stock_quantity = ?, price = ? WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, variant.getSize());
            ps.setString(2, variant.getColor());
            ps.setInt(3, variant.getStockQuantity());
            ps.setBigDecimal(4, variant.getPrice());
            ps.setInt(5, variant.getVariantId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteVariant(int variantId) {

        String sql = "DELETE FROM product_variants WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public ProductVariant getVariantById(int variantId) {

        String sql = "SELECT * FROM product_variants WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapVariant(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<ProductVariant> getVariantsByProductId(int productId) {

        String sql = "SELECT * FROM product_variants WHERE product_id = ? ORDER BY variant_id";

        return getVariants(sql, productId);
    }

    @Override
    public List<ProductVariant> getVariantsBySize(String size) {

        String sql = "SELECT * FROM product_variants WHERE size = ?";

        return getVariants(sql, size);
    }

    @Override
    public List<ProductVariant> getVariantsByColor(String color) {

        String sql = "SELECT * FROM product_variants WHERE color = ?";

        return getVariants(sql, color);
    }

    @Override
    public List<ProductVariant> getVariantsBySizeAndColor(String size, String color) {

        String sql = "SELECT * FROM product_variants WHERE size = ? AND color = ?";

        List<ProductVariant> variants = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, size);
            ps.setString(2, color);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    variants.add(mapVariant(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return variants;
    }

    @Override
    public ProductVariant getVariantByProductSizeAndColor(
            int productId, String size, String color) {

        String sql = "SELECT * FROM product_variants "
                   + "WHERE product_id = ? AND size = ? AND color = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setString(2, size);
            ps.setString(3, color);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapVariant(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean updateStock(int variantId, int quantity) {

        if (quantity < 0) {
            return false;
        }

        String sql = "UPDATE product_variants SET stock_quantity = ? "
                   + "WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, variantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean increaseStock(int variantId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE product_variants "
                   + "SET stock_quantity = stock_quantity + ? "
                   + "WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, variantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean decreaseStock(int variantId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE product_variants "
                   + "SET stock_quantity = stock_quantity - ? "
                   + "WHERE variant_id = ? AND stock_quantity >= ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, variantId);
            ps.setInt(3, quantity);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean isVariantAvailable(int variantId) {

        String sql = "SELECT 1 FROM product_variants "
                   + "WHERE variant_id = ? AND stock_quantity > 0";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean isQuantityAvailable(int variantId, int quantity) {

        if (quantity <= 0) {
            return false;
        }

        String sql = "SELECT 1 FROM product_variants "
                   + "WHERE variant_id = ? AND stock_quantity >= ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);
            ps.setInt(2, quantity);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateVariantPrice(int variantId, BigDecimal price) {

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        String sql = "UPDATE product_variants SET price = ? WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, price);
            ps.setInt(2, variantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public List<ProductVariant> getAvailableVariants(int productId) {

        String sql = "SELECT * FROM product_variants "
                   + "WHERE product_id = ? AND stock_quantity > 0";

        return getVariants(sql, productId);
    }

    @Override
    public boolean variantExists(int productId, String size, String color) {

        String sql = "SELECT 1 FROM product_variants "
                   + "WHERE product_id = ? AND size = ? AND color = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setString(2, size);
            ps.setString(3, color);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private List<ProductVariant> getVariants(String sql, int value) {

        List<ProductVariant> variants = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, value);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    variants.add(mapVariant(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return variants;
    }

    private List<ProductVariant> getVariants(String sql, String value) {

        List<ProductVariant> variants = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, value);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    variants.add(mapVariant(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return variants;
    }

    private ProductVariant mapVariant(ResultSet rs) throws SQLException {

        ProductVariant variant = new ProductVariant();

        variant.setVariantId(rs.getInt("variant_id"));
        variant.setProductId(rs.getInt("product_id"));
        variant.setSize(rs.getString("size"));
        variant.setColor(rs.getString("color"));
        variant.setStockQuantity(rs.getInt("stock_quantity"));
        variant.setPrice(rs.getBigDecimal("price"));

        return variant;
    }
}
