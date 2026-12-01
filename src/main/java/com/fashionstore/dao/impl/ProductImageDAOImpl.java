
package com.fashionstore.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.ProductImageDAO;
import com.fashionstore.model.ProductImage;
import com.fashionstore.util.DBConnection;

public class ProductImageDAOImpl implements ProductImageDAO {

    @Override
    public boolean addProductImage(ProductImage productImage) {

        String sql = "INSERT INTO product_images (product_id, image_url) "
                   + "VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, productImage.getProductId());
            ps.setString(2, productImage.getImageUrl());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        productImage.setImageId(rs.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean updateProductImage(ProductImage productImage) {

        String sql = "UPDATE product_images SET image_url = ? "
                   + "WHERE image_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, productImage.getImageUrl());
            ps.setInt(2, productImage.getImageId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public boolean deleteProductImage(int imageId) {

        String sql = "DELETE FROM product_images WHERE image_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, imageId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public ProductImage getProductImageById(int imageId) {

        String sql = "SELECT * FROM product_images WHERE image_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, imageId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProductImage(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<ProductImage> getImagesByProductId(int productId) {

        List<ProductImage> images = new ArrayList<>();

        String sql = "SELECT * FROM product_images "
                   + "WHERE product_id = ? ORDER BY image_id";

        try (Connection con = DBConnection.getConnection()) {

            // TEMPORARY DATABASE DIAGNOSTIC
            String checkSql =
                    "SELECT @@server_uuid, @@datadir, @@port, DATABASE()";

            try (PreparedStatement checkPs =
                         con.prepareStatement(checkSql);
                 ResultSet checkRs = checkPs.executeQuery()) {

                if (checkRs.next()) {
                    System.out.println("===== JAVA DATABASE DETAILS =====");
                    System.out.println(
                            "JAVA SERVER UUID: " + checkRs.getString(1));
                    System.out.println(
                            "JAVA DATA DIRECTORY: " + checkRs.getString(2));
                    System.out.println(
                            "JAVA PORT: " + checkRs.getInt(3));
                    System.out.println(
                            "JAVA DATABASE: " + checkRs.getString(4));
                    System.out.println("=================================");
                }
            }

            // FETCH PRODUCT IMAGES
            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, productId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        ProductImage image = mapProductImage(rs);
                        images.add(image);

                        System.out.println(
                                "JAVA IMAGE ID: " + image.getImageId()
                                + " | PRODUCT ID: " + image.getProductId()
                                + " | IMAGE URL: " + image.getImageUrl());
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return images;
    }

    @Override
    public ProductImage getFirstImageByProductId(int productId) {

        String sql = "SELECT * FROM product_images "
                   + "WHERE product_id = ? ORDER BY image_id LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProductImage(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean deleteImagesByProductId(int productId) {

        String sql = "DELETE FROM product_images WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    @Override
    public int getImageCountByProductId(int productId) {

        String sql = "SELECT COUNT(*) FROM product_images WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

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

    private ProductImage mapProductImage(ResultSet rs) throws SQLException {

        ProductImage image = new ProductImage();

        image.setImageId(rs.getInt("image_id"));
        image.setProductId(rs.getInt("product_id"));
        image.setImageUrl(rs.getString("image_url"));

        return image;
    }
}
