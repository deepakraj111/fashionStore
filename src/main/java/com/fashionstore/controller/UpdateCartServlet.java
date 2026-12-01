
package com.fashionstore.controller;

import java.io.IOException;

import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.ProductVariantDAO;
import com.fashionstore.dao.impl.CartItemDAOImpl;
import com.fashionstore.dao.impl.ProductVariantDAOImpl;
import com.fashionstore.model.CartItem;
import com.fashionstore.model.ProductVariant;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/update-cart")
public class UpdateCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartItemDAO cartItemDAO;
    private ProductVariantDAO variantDAO;

    @Override
    public void init() throws ServletException {
        cartItemDAO = new CartItemDAOImpl();
        variantDAO = new ProductVariantDAOImpl();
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
        int quantity;

        try {
            cartItemId = Integer.parseInt(
                    request.getParameter("cartItemId"));

            quantity = Integer.parseInt(
                    request.getParameter("quantity"));

        } catch (NumberFormatException e) {
            response.sendRedirect(
                    contextPath + "/cart?updateStatus=invalid");
            return;
        }

        if (cartItemId <= 0 || quantity <= 0) {
            response.sendRedirect(
                    contextPath + "/cart?updateStatus=invalid");
            return;
        }

        try {

            // Retrieve the selected cart item.
            CartItem cartItem =
                    cartItemDAO.getCartItemById(cartItemId);

            // Verify that this cart item belongs to the logged-in user.
            if (cartItem == null ||
                    cartItem.getUserId() != user.getUserId()) {

                response.sendRedirect(
                        contextPath + "/cart?updateStatus=invalid");
                return;
            }

            // Retrieve the selected product variant.
            ProductVariant variant =
                    variantDAO.getVariantByProductSizeAndColor(
                            cartItem.getProductId(),
                            cartItem.getSize(),
                            cartItem.getColor());

            if (variant == null ||
                    quantity > variant.getStockQuantity()) {

                response.sendRedirect(
                        contextPath + "/cart?updateStatus=stock");
                return;
            }

            // Update the quantity in the database.
            boolean updated =
                    cartItemDAO.updateCartItemQuantity(
                            cartItemId, quantity);

            if (updated) {

                // Refresh the cart count in the session.
                session.setAttribute(
                        "cartItemCount",
                        cartItemDAO.getTotalQuantity(user.getUserId()));

                response.sendRedirect(
                        contextPath + "/cart?updateStatus=updated");

            } else {

                response.sendRedirect(
                        contextPath + "/cart?updateStatus=error");
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    contextPath + "/cart?updateStatus=error");
        }
    }
}
