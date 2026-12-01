
package com.fashionstore.controller;

import java.io.IOException;
import java.util.List;

import com.fashionstore.dao.CartDAO;
import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.ProductVariantDAO;

import com.fashionstore.dao.impl.CartDAOImpl;
import com.fashionstore.dao.impl.CartItemDAOImpl;
import com.fashionstore.dao.impl.ProductVariantDAOImpl;

import com.fashionstore.model.Cart;
import com.fashionstore.model.CartItem;
import com.fashionstore.model.ProductVariant;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/add-to-cart")
public class AddToCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;
    private ProductVariantDAO variantDAO;

    @Override
    public void init() throws ServletException {
        cartDAO = new CartDAOImpl();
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

            response.sendRedirect(
                contextPath + "/login?cartLoginRequired=true"
            );
            return;
        }

        User user = (User) session.getAttribute("loggedInUser");
        int userId = user.getUserId();

        int productId;
        int quantity;

        try {
            productId = Integer.parseInt(
                request.getParameter("productId")
            );

            quantity = Integer.parseInt(
                request.getParameter("quantity")
            );

        } catch (NumberFormatException e) {
            response.sendRedirect(contextPath + "/products");
            return;
        }

        if (productId <= 0 || quantity <= 0) {
            redirectWithStatus(
                response, contextPath, productId, "invalid"
            );
            return;
        }

        String variantSelection =
            request.getParameter("variantSelection");

        if (variantSelection == null ||
            !variantSelection.contains("::")) {

            redirectWithStatus(
                response, contextPath, productId, "invalid"
            );
            return;
        }

        String[] selectedVariant =
            variantSelection.split("::", 2);

        String size = selectedVariant[0].trim();
        String color = selectedVariant[1].trim();

        if (size.isEmpty() || color.isEmpty()) {
            redirectWithStatus(
                response, contextPath, productId, "invalid"
            );
            return;
        }

        try {
            ProductVariant variant =
                variantDAO.getVariantByProductSizeAndColor(
                    productId, size, color
                );

            if (variant == null) {
                redirectWithStatus(
                    response, contextPath, productId, "unavailable"
                );
                return;
            }

            List<CartItem> existingItems =
                cartItemDAO.getCartItemsByUserId(userId);

            int existingQuantity = 0;

            for (CartItem item : existingItems) {

                if (item.getProductId() == productId
                    && size.equals(item.getSize())
                    && color.equals(item.getColor())) {

                    existingQuantity = item.getQuantity();
                    break;
                }
            }

            if (existingQuantity + quantity >
                variant.getStockQuantity()) {

                redirectWithStatus(
                    response, contextPath, productId,
                    "insufficientStock"
                );
                return;
            }

            if (!cartDAO.cartExists(userId)) {

                Cart cart = new Cart();
                cart.setUserId(userId);

                if (!cartDAO.createCart(cart)) {
                    redirectWithStatus(
                        response, contextPath, productId, "error"
                    );
                    return;
                }
            }

            CartItem cartItem = new CartItem();

            cartItem.setUserId(userId);
            cartItem.setProductId(productId);
            cartItem.setSize(size);
            cartItem.setColor(color);
            cartItem.setQuantity(quantity);

            boolean added = cartItemDAO.addCartItem(cartItem);

            if (added) {

                // Immediately update the navbar cart count.
                int updatedCartCount =
                    cartItemDAO.getTotalQuantity(userId);

                session.setAttribute(
                    "cartItemCount", updatedCartCount
                );

                redirectWithStatus(
                    response, contextPath, productId, "added"
                );

            } else {

                redirectWithStatus(
                    response, contextPath, productId, "error"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            redirectWithStatus(
                response, contextPath, productId, "error"
            );
        }
    }

    private void redirectWithStatus(
            HttpServletResponse response,
            String contextPath,
            int productId,
            String status) throws IOException {

        response.sendRedirect(
            contextPath + "/product-details?id="
            + productId + "&cartStatus=" + status
        );
    }
}
