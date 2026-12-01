



package com.fashionstore.dao;

import java.math.BigDecimal;
import java.util.List;

import com.fashionstore.model.Product;

public interface ProductDAO {

    // Basic product operations
    boolean addProduct(Product product);

    boolean updateProduct(Product product);

    boolean deleteProduct(int productId);

    Product getProductById(int productId);

    List<Product> getAllProducts();

    // Search functionality
    List<Product> searchProducts(String keyword);

    List<Product> searchProductsWithPagination(
            String keyword, int pageNumber, int pageSize);

    // Category filtering
    List<Product> getProductsByCategory(String category);

    List<Product> getProductsByCategoryWithPagination(
            String category, int pageNumber, int pageSize);

    // Brand filtering
    List<Product> getProductsByBrand(String brand);

    // Price filtering
    List<Product> getProductsByPriceRange(
            BigDecimal minPrice, BigDecimal maxPrice);

    // Size and colour filtering
    List<Product> getProductsBySize(String size);

    List<Product> getProductsByColor(String color);

    // Availability
    List<Product> getAvailableProducts();

    // Sorting
    List<Product> getProductsByPriceLowToHigh();

    List<Product> getProductsByPriceHighToLow();

    List<Product> getNewestProducts();

    // General pagination
    List<Product> getProductsWithPagination(
            int pageNumber, int pageSize);

    // Product counts
    int getTotalProductCount();

    int getFilteredProductCount(
            String keyword, String category);

    // Combined filtering, sorting and pagination
    List<Product> getFilteredProducts(
            String keyword,
            String category,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String size,
            String color,
            String sortBy,
            int pageNumber,
            int pageSize
    );

    // Count products after applying all selected filters
    int getFilteredProductCount(
            String keyword,
            String category,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String size,
            String color
    );
}
