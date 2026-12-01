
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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAOImpl();
    }

    // Display registration page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
                         throws ServletException, IOException {

        request.getRequestDispatcher(
                "/WEB-INF/views/register.jsp"
        ).forward(request, response);
    }

    // Process registration form
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
                          throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");

        String addressLine1 = request.getParameter("addressLine1");
        String addressLine2 = request.getParameter("addressLine2");
        String city = request.getParameter("city");
        String state = request.getParameter("state");
        String postalCode = request.getParameter("postalCode");

        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {

            // Validate required fields
            if (isEmpty(fullName)
                    || isEmpty(email)
                    || isEmpty(phone)
                    || isEmpty(addressLine1)
                    || isEmpty(city)
                    || isEmpty(state)
                    || isEmpty(postalCode)
                    || isEmpty(password)
                    || isEmpty(confirmPassword)) {

                request.setAttribute("errorMessage",
                        "Please fill in all required fields.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/register.jsp"
                ).forward(request, response);

                return;
            }

            // Clean input values
            fullName = fullName.trim();
            email = email.trim().toLowerCase();
            phone = phone.trim();

            addressLine1 = addressLine1.trim();
            addressLine2 = addressLine2 == null
                    ? null : addressLine2.trim();

            city = city.trim();
            state = state.trim();
            postalCode = postalCode.trim();

            // Check password confirmation
            if (!password.equals(confirmPassword)) {

                request.setAttribute("errorMessage",
                        "Password and confirm password do not match.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/register.jsp"
                ).forward(request, response);

                return;
            }

            // Check existing email
            if (userDAO.emailExists(email)) {

                request.setAttribute("errorMessage",
                        "This email address is already registered.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/register.jsp"
                ).forward(request, response);

                return;
            }

            // Check existing phone number
            if (userDAO.phoneNumberExists(phone)) {

                request.setAttribute("errorMessage",
                        "This phone number is already registered.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/register.jsp"
                ).forward(request, response);

                return;
            }

            // Create customer object
            User user = new User();

            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);

            // Set delivery address
            user.setAddressLine1(addressLine1);
            user.setAddressLine2(addressLine2);
            user.setCity(city);
            user.setState(state);
            user.setPostalCode(postalCode);

            // Set password
            user.setPassword(password);

            // Save customer in database
            boolean registered = userDAO.registerUser(user);

            if (registered) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/login?registered=true"
                );

            } else {

                request.setAttribute("errorMessage",
                        "Registration failed. Please try again.");

                request.getRequestDispatcher(
                        "/WEB-INF/views/register.jsp"
                ).forward(request, response);
            }

        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute("errorMessage",
                    "Something went wrong. Please try again later.");

            request.getRequestDispatcher(
                    "/WEB-INF/views/register.jsp"
            ).forward(request, response);
        }
    }

    // Check whether a field is empty
    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
