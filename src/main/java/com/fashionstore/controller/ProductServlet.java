

package com.fashionstore.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.impl.ProductDAOImpl;
import com.fashionstore.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        productDAO = new ProductDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        int pageSize = 12;
        int pageNumber = 1;

        String search = clean(request.getParameter("search"));
        String category = clean(request.getParameter("category"));
        String brand = clean(request.getParameter("brand"));
        String size = clean(request.getParameter("size"));
        String color = clean(request.getParameter("color"));
        String sortBy = clean(request.getParameter("sortBy"));

        BigDecimal minPrice = parsePrice(
                request.getParameter("minPrice"));

        BigDecimal maxPrice = parsePrice(
                request.getParameter("maxPrice"));

        try {
            pageNumber = Integer.parseInt(
                    request.getParameter("page"));

            if (pageNumber < 1) {
                pageNumber = 1;
            }

        } catch (NumberFormatException | NullPointerException e) {
            pageNumber = 1;
        }

        try {

            int totalProducts = productDAO.getFilteredProductCount(
                    search, category, brand,
                    minPrice, maxPrice, size, color);

            int totalPages = (int) Math.ceil(
                    (double) totalProducts / pageSize);

            if (totalPages > 0 && pageNumber > totalPages) {
                pageNumber = totalPages;
            }

            List<Product> products = productDAO.getFilteredProducts(
                    search,
                    category,
                    brand,
                    minPrice,
                    maxPrice,
                    size,
                    color,
                    sortBy,
                    pageNumber,
                    pageSize
            );

            request.setAttribute("products", products);
            request.setAttribute("currentPage", pageNumber);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalProducts", totalProducts);

            request.setAttribute("search", search);
            request.setAttribute("selectedCategory", category);
            request.setAttribute("selectedBrand", brand);
            request.setAttribute("selectedSize", size);
            request.setAttribute("selectedColor", color);
            request.setAttribute("selectedSort", sortBy);

            request.setAttribute("minPrice", minPrice);
            request.setAttribute("maxPrice", maxPrice);

        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute(
                    "errorMessage",
                    "Unable to load products. Please try again later.");

            request.setAttribute("products", List.of());
            request.setAttribute("totalProducts", 0);
            request.setAttribute("totalPages", 0);
            request.setAttribute("currentPage", pageNumber);
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/products.jsp"
        ).forward(request, response);
    }

    private String clean(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }

    private BigDecimal parsePrice(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            BigDecimal price = new BigDecimal(value.trim());

            if (price.compareTo(BigDecimal.ZERO) < 0) {
                return null;
            }

            return price;

        } catch (NumberFormatException e) {
            return null;
        }
    }
}
