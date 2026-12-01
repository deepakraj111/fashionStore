
package com.fashionstore.controller;

import java.io.IOException;
import java.util.List;

import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.CheckoutDAO;
import com.fashionstore.dao.UserDAO;
import com.fashionstore.dao.impl.CartItemDAOImpl;
import com.fashionstore.dao.impl.CheckoutDAOImpl;
import com.fashionstore.dao.impl.UserDAOImpl;
import com.fashionstore.model.CartItem;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartItemDAO cartItemDAO;
    private CheckoutDAO checkoutDAO;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        cartItemDAO = new CartItemDAOImpl();
        checkoutDAO = new CheckoutDAOImpl();
        userDAO = new UserDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("loggedInUser") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        User loggedInUser =
            (User) session.getAttribute("loggedInUser");

        int userId = loggedInUser.getUserId();

        try {
            List<CartItem> cartItems =
                cartItemDAO.getCartItemsByUserId(userId);

            if (cartItems == null || cartItems.isEmpty()) {
                response.sendRedirect(
                    request.getContextPath() + "/cart"
                );
                return;
            }

            User user = userDAO.getUserById(userId);

            if (user == null) {
                response.sendRedirect(
                    request.getContextPath() + "/login"
                );
                return;
            }

            request.setAttribute("user", user);
            request.setAttribute(
                "cartTotal",
                cartItemDAO.getCartTotal(userId)
            );
            request.setAttribute(
                "totalQuantity",
                cartItemDAO.getTotalQuantity(userId)
            );

            request.getRequestDispatcher(
                "/WEB-INF/views/checkout.jsp"
            ).forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();

            response.sendRedirect(
                request.getContextPath() + "/cart?error=checkout"
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("loggedInUser") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        User loggedInUser =
            (User) session.getAttribute("loggedInUser");

        int userId = loggedInUser.getUserId();

        String paymentMethod =
            request.getParameter("paymentMethod");

        if (!"COD".equals(paymentMethod)) {
            response.sendRedirect(
                request.getContextPath() + "/checkout?error=payment"
            );
            return;
        }

        try {
            int orderId =
                checkoutDAO.placeOrder(userId, paymentMethod);

            if (orderId > 0) {

                session.setAttribute("cartItemCount", 0);

                response.sendRedirect(
                    request.getContextPath()
                    + "/order-confirmation?orderId=" + orderId
                );

            } else {
                response.sendRedirect(
                    request.getContextPath() + "/checkout?error=failed"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();

            response.sendRedirect(
                request.getContextPath() + "/checkout?error=failed"
            );
        }
    }
}
