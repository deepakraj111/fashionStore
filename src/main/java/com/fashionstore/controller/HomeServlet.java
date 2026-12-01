
package com.fashionstore.controller;

import java.io.IOException;
import java.util.List;

import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.impl.ProductDAOImpl;
import com.fashionstore.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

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

        try {
            List<Product> products =
                    productDAO.getProductsWithPagination(1, 8);

            request.setAttribute("products", products);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute(
                "errorMessage",
                "Unable to load homepage products. Please try again later."
            );
        }

        request.getRequestDispatcher(
            "/WEB-INF/views/home.jsp"
        ).forward(request, response);
    }
}
