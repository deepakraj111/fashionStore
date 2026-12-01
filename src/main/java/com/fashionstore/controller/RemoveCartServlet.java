
package com.fashionstore.controller;

import java.io.IOException;

import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.impl.CartItemDAOImpl;
import com.fashionstore.model.CartItem;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/remove-cart-item")
public class RemoveCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartItemDAO cartItemDAO;

    @Override
    public void init() throws ServletException {
        cartItemDAO = new CartItemDAOImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        String contextPath = request.getContextPath();

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("loggedInUser") == null) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");

        int cartItemId;

        try {
            cartItemId = Integer.parseInt(
                    request.getParameter("cartItemId"));
        } catch (NumberFormatException e) {
            response.sendRedirect(
                    contextPath + "/cart?removeStatus=invalid");
            return;
        }

        if (cartItemId <= 0) {
            response.sendRedirect(
                    contextPath + "/cart?removeStatus=invalid");
            return;
        }

        try {

            // Retrieve the cart item.
            CartItem cartItem =
                    cartItemDAO.getCartItemById(cartItemId);

            // Make sure the item belongs to the logged-in customer.
            if (cartItem == null ||
                    cartItem.getUserId() != user.getUserId()) {

                response.sendRedirect(
                        contextPath + "/cart?removeStatus=invalid");
                return;
            }

            // Remove the item from the database.
            boolean removed =
                    cartItemDAO.removeCartItem(cartItemId);

            if (removed) {

                // Refresh the cart count in the session.
                session.setAttribute(
                        "cartItemCount",
                        cartItemDAO.getTotalQuantity(user.getUserId()));

                response.sendRedirect(
                        contextPath + "/cart?removeStatus=removed");

            } else {

                response.sendRedirect(
                        contextPath + "/cart?removeStatus=error");
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    contextPath + "/cart?removeStatus=error");
        }
    }
}
