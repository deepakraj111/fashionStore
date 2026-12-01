



package com.fashionstore.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.ProductDAO;
import com.fashionstore.model.Product;
import com.fashionstore.util.DBConnection;

public class ProductDAOImpl implements ProductDAO {

    @Override
    public boolean addProduct(Product product) {

        String sql = "INSERT INTO products "
                + "(product_name, description, category, brand, price, image_url) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(
                    sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, product.getProductName());
                ps.setString(2, product.getDescription());
                ps.setString(3, product.getCategory());
                ps.setString(4, product.getBrand());
                ps.setBigDecimal(5, product.getPrice());
                ps.setString(6, product.getImageUrl());

                if (ps.executeUpdate() > 0) {

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            product.setProductId(rs.getInt(1));
                        }
                    }

                    return true;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateProduct(Product product) {

        String sql = "UPDATE products SET "
                + "product_name = ?, description = ?, category = ?, "
                + "brand = ?, price = ?, image_url = ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, product.getProductName());
                ps.setString(2, product.getDescription());
                ps.setString(3, product.getCategory());
                ps.setString(4, product.getBrand());
                ps.setBigDecimal(5, product.getPrice());
                ps.setString(6, product.getImageUrl());
                ps.setInt(7, product.getProductId());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteProduct(int productId) {

        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return false;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, productId);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public Product getProductById(int productId) {

        String sql = productSelect() + " WHERE p.product_id = ?";

        List<Product> products = executeProductQuery(sql, productId);

        return products.isEmpty() ? null : products.get(0);
    }

    @Override
    public List<Product> getAllProducts() {

        String sql = productSelect() + " ORDER BY p.product_id DESC";

        return executeProductQuery(sql);
    }

    @Override
    public List<Product> searchProducts(String keyword) {

        String sql = productSelect()
                + " WHERE p.product_name LIKE ? "
                + "OR p.description LIKE ? "
                + "OR p.brand LIKE ? "
                + "OR p.category LIKE ? "
                + "ORDER BY p.product_id DESC";

        String search = "%" + keyword + "%";

        return executeProductQuery(
                sql, search, search, search, search);
    }

    @Override
    public List<Product> searchProductsWithPagination(
            String keyword, int pageNumber, int pageSize) {

        if (pageNumber < 1 || pageSize < 1) {
            return new ArrayList<>();
        }

        int offset = (pageNumber - 1) * pageSize;

        String sql = productSelect()
                + " WHERE p.product_name LIKE ? "
                + "OR p.description LIKE ? "
                + "OR p.brand LIKE ? "
                + "OR p.category LIKE ? "
                + "ORDER BY p.product_id DESC LIMIT ? OFFSET ?";

        String search = "%" + keyword + "%";

        return executeProductQuery(
                sql, search, search, search, search,
                pageSize, offset);
    }

    @Override
    public List<Product> getProductsByCategory(String category) {

        String sql = productSelect()
                + " WHERE p.category = ? "
                + "ORDER BY p.product_id DESC";

        return executeProductQuery(sql, category);
    }

    @Override
    public List<Product> getProductsByCategoryWithPagination(
            String category, int pageNumber, int pageSize) {

        if (pageNumber < 1 || pageSize < 1) {
            return new ArrayList<>();
        }

        int offset = (pageNumber - 1) * pageSize;

        String sql = productSelect()
                + " WHERE p.category = ? "
                + "ORDER BY p.product_id DESC LIMIT ? OFFSET ?";

        return executeProductQuery(
                sql, category, pageSize, offset);
    }

    @Override
    public List<Product> getProductsByBrand(String brand) {

        String sql = productSelect()
                + " WHERE p.brand = ? "
                + "ORDER BY p.product_id DESC";

        return executeProductQuery(sql, brand);
    }

    @Override
    public List<Product> getProductsByPriceRange(
            BigDecimal minPrice, BigDecimal maxPrice) {

        String sql = productSelect()
                + " WHERE p.price BETWEEN ? AND ? "
                + "ORDER BY p.price ASC";

        return executeProductQuery(sql, minPrice, maxPrice);
    }

    @Override
    public List<Product> getProductsBySize(String size) {

        String sql = productSelect()
                + " WHERE EXISTS ("
                + "SELECT 1 FROM product_variants v "
                + "WHERE v.product_id = p.product_id "
                + "AND v.size = ?) "
                + "ORDER BY p.product_id DESC";

        return executeProductQuery(sql, size);
    }

    @Override
    public List<Product> getProductsByColor(String color) {

        String sql = productSelect()
                + " WHERE EXISTS ("
                + "SELECT 1 FROM product_variants v "
                + "WHERE v.product_id = p.product_id "
                + "AND v.color = ?) "
                + "ORDER BY p.product_id DESC";

        return executeProductQuery(sql, color);
    }

    @Override
    public List<Product> getAvailableProducts() {

        String sql = productSelect()
                + " WHERE EXISTS ("
                + "SELECT 1 FROM product_variants v "
                + "WHERE v.product_id = p.product_id "
                + "AND v.stock_quantity > 0) "
                + "ORDER BY p.product_id DESC";

        return executeProductQuery(sql);
    }

    @Override
    public List<Product> getProductsByPriceLowToHigh() {

        String sql = productSelect() + " ORDER BY p.price ASC";

        return executeProductQuery(sql);
    }

    @Override
    public List<Product> getProductsByPriceHighToLow() {

        String sql = productSelect() + " ORDER BY p.price DESC";

        return executeProductQuery(sql);
    }

    @Override
    public List<Product> getNewestProducts() {

        String sql = productSelect() + " ORDER BY p.created_at DESC";

        return executeProductQuery(sql);
    }

    @Override
    public List<Product> getProductsWithPagination(
            int pageNumber, int pageSize) {

        if (pageNumber < 1 || pageSize < 1) {
            return new ArrayList<>();
        }

        int offset = (pageNumber - 1) * pageSize;

        String sql = productSelect()
                + " ORDER BY p.product_id DESC LIMIT ? OFFSET ?";

        return executeProductQuery(sql, pageSize, offset);
    }

    @Override
    public int getTotalProductCount() {

        return getCount("SELECT COUNT(*) FROM products");
    }

    @Override
    public int getFilteredProductCount(
            String keyword, String category) {

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM products p WHERE 1=1");

        List<Object> parameters = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {

            sql.append(" AND (p.product_name LIKE ? "
                    + "OR p.description LIKE ? "
                    + "OR p.brand LIKE ? "
                    + "OR p.category LIKE ?)");

            String search = "%" + keyword.trim() + "%";

            parameters.add(search);
            parameters.add(search);
            parameters.add(search);
            parameters.add(search);
        }

        if (category != null && !category.trim().isEmpty()) {

            sql.append(" AND p.category = ?");
            parameters.add(category.trim());
        }

        return getCount(sql.toString(), parameters.toArray());
    }

    // Combined product filtering, sorting and pagination
    @Override
    public List<Product> getFilteredProducts(
            String keyword,
            String category,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String size,
            String color,
            String sortBy,
            int pageNumber,
            int pageSize) {

        List<Product> products = new ArrayList<>();

        if (pageNumber < 1 || pageSize < 1) {
            return products;
        }

        StringBuilder sql = new StringBuilder(productSelect());

        List<Object> parameters = new ArrayList<>();

        appendFilterConditions(
                sql, parameters,
                keyword, category, brand,
                minPrice, maxPrice, size, color);

        // Only allow predefined sorting options
        if ("price-low-to-high".equals(sortBy)) {

            sql.append(" ORDER BY p.price ASC");

        } else if ("price-high-to-low".equals(sortBy)) {

            sql.append(" ORDER BY p.price DESC");

        } else if ("newest".equals(sortBy)) {

            sql.append(" ORDER BY p.created_at DESC");

        } else {

            sql.append(" ORDER BY p.product_id DESC");
        }

        int offset = (pageNumber - 1) * pageSize;

        sql.append(" LIMIT ? OFFSET ?");

        parameters.add(pageSize);
        parameters.add(offset);

        return executeProductQuery(
                sql.toString(), parameters.toArray());
    }

    // Count products after applying all selected filters
    @Override
    public int getFilteredProductCount(
            String keyword,
            String category,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String size,
            String color) {

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM products p");

        List<Object> parameters = new ArrayList<>();

        appendFilterConditions(
                sql, parameters,
                keyword, category, brand,
                minPrice, maxPrice, size, color);

        return getCount(sql.toString(), parameters.toArray());
    }

    // Build common conditions for combined filters
    private void appendFilterConditions(
            StringBuilder sql,
            List<Object> parameters,
            String keyword,
            String category,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String size,
            String color) {

        sql.append(" WHERE 1=1");

        if (keyword != null && !keyword.trim().isEmpty()) {

            sql.append(" AND (p.product_name LIKE ? "
                    + "OR p.description LIKE ? "
                    + "OR p.brand LIKE ? "
                    + "OR p.category LIKE ?)");

            String search = "%" + keyword.trim() + "%";

            parameters.add(search);
            parameters.add(search);
            parameters.add(search);
            parameters.add(search);
        }

        if (category != null && !category.trim().isEmpty()) {

            sql.append(" AND p.category = ?");
            parameters.add(category.trim());
        }

        if (brand != null && !brand.trim().isEmpty()) {

            sql.append(" AND p.brand = ?");
            parameters.add(brand.trim());
        }

        if (minPrice != null) {

            sql.append(" AND p.price >= ?");
            parameters.add(minPrice);
        }

        if (maxPrice != null) {

            sql.append(" AND p.price <= ?");
            parameters.add(maxPrice);
        }

        // Size and colour must match the same product variant
        if ((size != null && !size.trim().isEmpty())
                || (color != null && !color.trim().isEmpty())) {

            sql.append(" AND EXISTS ("
                    + "SELECT 1 FROM product_variants v "
                    + "WHERE v.product_id = p.product_id");

            if (size != null && !size.trim().isEmpty()) {

                sql.append(" AND v.size = ?");
                parameters.add(size.trim());
            }

            if (color != null && !color.trim().isEmpty()) {

                sql.append(" AND v.color = ?");
                parameters.add(color.trim());
            }

            sql.append(")");
        }
    }

    // Common product SELECT query with calculated stock
    private String productSelect() {

        return "SELECT p.*, "
                + "COALESCE(v.total_stock, 0) AS total_stock "
                + "FROM products p "
                + "LEFT JOIN ("
                + "SELECT product_id, "
                + "SUM(stock_quantity) AS total_stock "
                + "FROM product_variants "
                + "GROUP BY product_id"
                + ") v ON p.product_id = v.product_id";
    }

    // Execute product SELECT queries
    private List<Product> executeProductQuery(
            String sql, Object... parameters) {

        List<Product> products = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return products;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (int i = 0; i < parameters.length; i++) {
                    ps.setObject(i + 1, parameters[i]);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        products.add(mapProduct(rs));
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    // Execute count queries
    private int getCount(String sql, Object... parameters) {

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return 0;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (int i = 0; i < parameters.length; i++) {
                    ps.setObject(i + 1, parameters[i]);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Convert database record into Product object
    private Product mapProduct(ResultSet rs) throws SQLException {

        Product product = new Product();

        product.setProductId(rs.getInt("product_id"));
        product.setProductName(rs.getString("product_name"));
        product.setDescription(rs.getString("description"));
        product.setCategory(rs.getString("category"));
        product.setBrand(rs.getString("brand"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setImageUrl(rs.getString("image_url"));
        product.setStockQuantity(rs.getInt("total_stock"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        product.setCreatedAt(createdAt);

        return product;
    }
}
