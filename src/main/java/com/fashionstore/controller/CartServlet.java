
package com.fashionstore.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.ProductVariantDAO;

import com.fashionstore.dao.impl.CartItemDAOImpl;
import com.fashionstore.dao.impl.ProductDAOImpl;
import com.fashionstore.dao.impl.ProductVariantDAOImpl;

import com.fashionstore.model.CartItem;
import com.fashionstore.model.Product;
import com.fashionstore.model.ProductVariant;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartItemDAO cartItemDAO;
    private ProductDAO productDAO;
    private ProductVariantDAO variantDAO;

    @Override
    public void init() throws ServletException {

        cartItemDAO = new CartItemDAOImpl();
        productDAO = new ProductDAOImpl();
        variantDAO = new ProductVariantDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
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

        int userId = user.getUserId();

        try {

            // Get all cart items belonging to this user
            List<CartItem> cartItems =
                    cartItemDAO.getCartItemsByUserId(userId);

            // Store product details using product ID
            Map<Integer, Product> productsById = new HashMap<>();

            // Store variant details using cart item ID
            Map<Integer, ProductVariant> variantsByCartItemId =
                    new HashMap<>();

            for (CartItem item : cartItems) {

                int productId = item.getProductId();

                Product product =
                        productDAO.getProductById(productId);

                if (product != null) {
                    productsById.put(productId, product);
                }

                ProductVariant variant =
                        variantDAO.getVariantByProductSizeAndColor(
                                productId,
                                item.getSize(),
                                item.getColor()
                        );

                if (variant != null) {
                    variantsByCartItemId.put(
                            item.getCartItemId(),
                            variant
                    );
                }
            }

            // Calculate cart subtotal
            BigDecimal cartTotal =
                    cartItemDAO.getCartTotal(userId);

            if (cartTotal == null) {
                cartTotal = BigDecimal.ZERO;
            }

            // Calculate total product quantity
            int totalQuantity =
                    cartItemDAO.getTotalQuantity(userId);

            // Update cart count in session for navbar
            session.setAttribute("cartItemCount", totalQuantity);

            // Send data to cart JSP
            request.setAttribute("cartItems", cartItems);
            request.setAttribute("productsById", productsById);
            request.setAttribute(
                    "variantsByCartItemId",
                    variantsByCartItemId
            );
            request.setAttribute("cartTotal", cartTotal);
            request.setAttribute("totalQuantity", totalQuantity);

        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute(
                    "errorMessage",
                    "Unable to load your cart. Please try again."
            );

            request.setAttribute("cartItems", List.of());
            request.setAttribute("productsById", new HashMap<>());
            request.setAttribute(
                    "variantsByCartItemId",
                    new HashMap<>()
            );
            request.setAttribute("cartTotal", BigDecimal.ZERO);
            request.setAttribute("totalQuantity", 0);

            session.setAttribute("cartItemCount", 0);
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/cart.jsp"
        ).forward(request, response);
    }
}
