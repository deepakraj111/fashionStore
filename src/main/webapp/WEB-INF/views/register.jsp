
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Create Account | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/auth.css">
</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />

    <main class="auth-container">

        <div class="auth-card">

            <h1>Create Account</h1>

            <p class="auth-subtitle">
                Join Fashion Store and explore your style.
            </p>

            <% if (request.getAttribute("errorMessage") != null) { %>
                <p class="auth-error">
                    <%= request.getAttribute("errorMessage") %>
                </p>
            <% } %>

            <form action="${pageContext.request.contextPath}/register"
                  method="post">

                <!-- Personal Details -->

                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text"
                           id="fullName"
                           name="fullName"
                           placeholder="Enter your full name"
                           required>
                </div>

                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email"
                           id="email"
                           name="email"
                           placeholder="Enter your email"
                           required>
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number</label>
                    <input type="tel"
                           id="phone"
                           name="phone"
                           placeholder="Enter your phone number"
                           required>
                </div>

                <!-- Delivery Address -->

                <h3>Delivery Address</h3>

                <div class="form-group">
                    <label for="addressLine1">Address Line 1</label>
                    <input type="text"
                           id="addressLine1"
                           name="addressLine1"
                           placeholder="House number, street name"
                           required>
                </div>

                <div class="form-group">
                    <label for="addressLine2">Address Line 2</label>
                    <input type="text"
                           id="addressLine2"
                           name="addressLine2"
                           placeholder="Area, landmark (optional)">
                </div>

                <div class="form-group">
                    <label for="city">City</label>
                    <input type="text"
                           id="city"
                           name="city"
                           placeholder="Enter your city"
                           required>
                </div>

                <div class="form-group">
                    <label for="state">State</label>
                    <input type="text"
                           id="state"
                           name="state"
                           placeholder="Enter your state"
                           required>
                </div>

                <div class="form-group">
                    <label for="postalCode">Postal Code</label>
                    <input type="text"
                           id="postalCode"
                           name="postalCode"
                           placeholder="Enter your postal code"
                           required>
                </div>

                <!-- Password Details -->

                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password"
                           id="password"
                           name="password"
                           placeholder="Create a password"
                           required>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm Password</label>
                    <input type="password"
                           id="confirmPassword"
                           name="confirmPassword"
                           placeholder="Confirm your password"
                           required>
                </div>

                <button type="submit" class="auth-button">
                    Create Account
                </button>

            </form>

            <p class="auth-switch">
                Already have an account?
                <a href="${pageContext.request.contextPath}/login">
                    Login
                </a>
            </p>

        </div>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>
