
package com.fashionstore.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.ProductImageDAO;
import com.fashionstore.dao.ProductVariantDAO;

import com.fashionstore.dao.impl.ProductDAOImpl;
import com.fashionstore.dao.impl.ProductImageDAOImpl;
import com.fashionstore.dao.impl.ProductVariantDAOImpl;

import com.fashionstore.model.Product;
import com.fashionstore.model.ProductImage;
import com.fashionstore.model.ProductVariant;

import com.fashionstore.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/product-details")
public class ProductDetailsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductDAO productDAO;
    private ProductImageDAO productImageDAO;
    private ProductVariantDAO productVariantDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAOImpl();
        productImageDAO = new ProductImageDAOImpl();
        productVariantDAO = new ProductVariantDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        String productIdValue = request.getParameter("id");

        if (productIdValue == null || productIdValue.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Product ID is required.");
            return;
        }

        int productId;

        try {
            productId = Integer.parseInt(productIdValue);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid product ID.");
            return;
        }

        Product product = productDAO.getProductById(productId);

        if (product == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Product not found.");
            return;
        }

        // Direct database diagnostic
        System.out.println("========== DATABASE DIAGNOSTIC ==========");

        String databaseSql =
                "SELECT @@hostname, @@port, DATABASE()";

        String imageSql =
                "SELECT image_id, product_id, image_url "
              + "FROM product_images "
              + "WHERE product_id = ? ORDER BY image_id";

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps =
                    con.prepareStatement(databaseSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("Server: " + rs.getString(1));
                    System.out.println("Port: " + rs.getInt(2));
                    System.out.println("Database: " + rs.getString(3));
                }
            }

            try (PreparedStatement ps =
                    con.prepareStatement(imageSql)) {

                ps.setInt(1, productId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        System.out.println(
                                "Image ID: " + rs.getInt("image_id")
                                + " | Product ID: " + rs.getInt("product_id")
                                + " | Image URL: " + rs.getString("image_url")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        System.out.println("=========================================");

        List<ProductImage> images =
                productImageDAO.getImagesByProductId(productId);

        List<ProductVariant> variants =
                productVariantDAO.getVariantsByProductId(productId);

        System.out.println("DAO image count: " + images.size());

        for (ProductImage image : images) {
            System.out.println("DAO Image URL: " + image.getImageUrl());
        }

        request.setAttribute("product", product);
        request.setAttribute("images", images);
        request.setAttribute("variants", variants);

        request.getRequestDispatcher(
                "/WEB-INF/views/product-details.jsp"
        ).forward(request, response);
    }
}
