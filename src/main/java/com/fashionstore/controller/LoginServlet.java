
package com.fashionstore.controller;

import java.io.IOException;

import com.fashionstore.dao.UserDAO;
import com.fashionstore.dao.impl.UserDAOImpl;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAOImpl();
    }

    // Display login page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // If customer is already logged in, open homepage
        if (session != null &&
                session.getAttribute("loggedInUser") != null) {

            response.sendRedirect(
                    request.getContextPath() + "/home"
            );
            return;
        }

        request.getRequestDispatcher(
                "/WEB-INF/views/login.jsp"
        ).forward(request, response);
    }

    // Process login form
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {

            if (email == null || email.trim().isEmpty()
                    || password == null || password.isEmpty()) {

                request.setAttribute("errorMessage",
                        "Please enter your email and password.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/login.jsp"
                ).forward(request, response);

                return;
            }

            email = email.trim().toLowerCase();

            User user = userDAO.loginUser(email, password);

            if (user != null) {

                HttpSession session = request.getSession(true);

                session.setAttribute("loggedInUser", user);

                response.sendRedirect(
                        request.getContextPath() + "/home"
                );

            } else {

                request.setAttribute("errorMessage",
                        "Invalid email or password.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/login.jsp"
                ).forward(request, response);
            }

        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute("errorMessage",
                    "Something went wrong. Please try again later.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/login.jsp"
            ).forward(request, response);
        }
    }
}
