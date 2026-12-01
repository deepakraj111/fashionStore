
package com.fashionstore.dao;

import java.util.List;
import java.math.BigDecimal;

import com.fashionstore.dao.impl.ProductDAOImpl;
import com.fashionstore.model.Product;

public class ProductDAOTest {

    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAOImpl();

        // TEST 1: Total product count
        System.out.println("\n========== TEST 1: TOTAL COUNT ==========");

        int total = productDAO.getTotalProductCount();

        System.out.println("Total products: " + total);


        // TEST 2: Get all products
        System.out.println("\n========== TEST 2: ALL PRODUCTS ==========");

        List<Product> products = productDAO.getAllProducts();

        for (Product p : products) {

            System.out.println("ID: " + p.getProductId());
            System.out.println("Name: " + p.getProductName());
            System.out.println("Category: " + p.getCategory());
            System.out.println("Brand: " + p.getBrand());
            System.out.println("Price: " + p.getPrice());
            System.out.println("Stock: " + p.getStockQuantity());
            System.out.println("----------------------------");
        }

        System.out.println("Products retrieved: " + products.size());


        // TEST 3: Get product by ID
        System.out.println("\n========== TEST 3: PRODUCT BY ID ==========");

        Product product = productDAO.getProductById(101);

        if (product != null) {

            System.out.println("ID: " + product.getProductId());
            System.out.println("Name: " + product.getProductName());
            System.out.println("Category: " + product.getCategory());
            System.out.println("Brand: " + product.getBrand());
            System.out.println("Price: " + product.getPrice());
            System.out.println("Stock: " + product.getStockQuantity());

        } else {

            System.out.println("Product with ID 101 not found.");
        }


        // TEST 4: Search products by name
        System.out.println("\n========== TEST 4: SEARCH PRODUCTS ==========");

        List<Product> searchResults =
                productDAO.searchProducts("Shirt");

        for (Product p : searchResults) {

            System.out.println(p.getProductId() + " - "
                    + p.getProductName());
        }

        System.out.println("Search results: " + searchResults.size());


        // TEST 5: Get products by category
        System.out.println("\n========== TEST 5: CATEGORY ==========");

        List<Product> categoryProducts =
                productDAO.getProductsByCategory("Men");

        for (Product p : categoryProducts) {

            System.out.println(p.getProductId() + " - "
                    + p.getProductName() + " - "
                    + p.getCategory());
        }

        System.out.println("Category results: " + categoryProducts.size());


        // TEST 6: Get products by brand
        System.out.println("\n========== TEST 6: BRAND ==========");

        List<Product> brandProducts =
                productDAO.getProductsByBrand("Nike");

        for (Product p : brandProducts) {

            System.out.println(p.getProductId() + " - "
                    + p.getProductName() + " - "
                    + p.getBrand());
        }

        System.out.println("Brand results: " + brandProducts.size());


        // TEST 7: Get products by price range
        System.out.println("\n========== TEST 7: PRICE RANGE ==========");

        List<Product> priceProducts =
                productDAO.getProductsByPriceRange(
                        new BigDecimal("500"),
                        new BigDecimal("2000"));

        for (Product p : priceProducts) {

            System.out.println(p.getProductId() + " - "
                    + p.getProductName() + " - "
                    + p.getPrice());
        }

        System.out.println("Price range results: " + priceProducts.size());


        // TEST 8: Get products by size
        System.out.println("\n========== TEST 8: SIZE ==========");

        List<Product> sizeProducts =
                productDAO.getProductsBySize("M");

        for (Product p : sizeProducts) {

            System.out.println(p.getProductId() + " - "
                    + p.getProductName());
        }

        System.out.println("Size results: " + sizeProducts.size());


        // TEST 9: Get products by colour
        System.out.println("\n========== TEST 9: COLOUR ==========");

        List<Product> colorProducts =
                productDAO.getProductsByColor("Blue");

        for (Product p : colorProducts) {

            System.out.println(p.getProductId() + " - "
                    + p.getProductName());
        }

        System.out.println("Colour results: " + colorProducts.size());


        // TEST 10: Available products
        System.out.println("\n========== TEST 10: AVAILABLE PRODUCTS ==========");

        List<Product> availableProducts =
                productDAO.getAvailableProducts();

        System.out.println("Available products: "
                + availableProducts.size());


        // TEST 11: Price low to high
        System.out.println("\n========== TEST 11: PRICE LOW TO HIGH ==========");

        List<Product> lowToHigh =
                productDAO.getProductsByPriceLowToHigh();

        for (Product p : lowToHigh) {

            System.out.println(p.getProductName()
                    + " - " + p.getPrice());
        }


        // TEST 12: Price high to low
        System.out.println("\n========== TEST 12: PRICE HIGH TO LOW ==========");

        List<Product> highToLow =
                productDAO.getProductsByPriceHighToLow();

        for (Product p : highToLow) {

            System.out.println(p.getProductName()
                    + " - " + p.getPrice());
        }


        // TEST 13: Newest products
        System.out.println("\n========== TEST 13: NEWEST PRODUCTS ==========");

        List<Product> newest =
                productDAO.getNewestProducts();

        System.out.println("Newest products retrieved: "
                + newest.size());


        // TEST 14: Pagination
        System.out.println("\n========== TEST 14: PAGINATION ==========");

        List<Product> paginated =
                productDAO.getProductsWithPagination(1, 5);

        for (Product p : paginated) {

            System.out.println(p.getProductId() + " - "
                    + p.getProductName());
        }

        System.out.println("Products on page 1: " + paginated.size());

        System.out.println("\n========== TESTING COMPLETED ==========");
    }
}
