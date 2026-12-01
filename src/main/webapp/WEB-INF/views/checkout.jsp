
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ page import="com.fashionstore.model.User" %>
<%@ page import="java.math.BigDecimal" %>

<%
    User user = (User) request.getAttribute("user");

    BigDecimal cartTotal =
            (BigDecimal) request.getAttribute("cartTotal");

    Integer totalQuantity =
            (Integer) request.getAttribute("totalQuantity");

    String error = request.getParameter("error");

    if (cartTotal == null) {
        cartTotal = BigDecimal.ZERO;
    }

    if (totalQuantity == null) {
        totalQuantity = 0;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Checkout | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/checkout.css">
</head>

<body>

    <%@ include file="partials/navbar.jsp" %>

    <main class="checkout-container">

        <h1 class="checkout-heading">Checkout</h1>

        <p class="checkout-subtitle">
            Review your delivery details and confirm your order.
        </p>

        <% if ("failed".equals(error)) { %>
            <div class="checkout-error">
                Unable to place your order. Please check your cart,
                product availability and delivery address, then try again.
            </div>
        <% } else if ("payment".equals(error)) { %>
            <div class="checkout-error">
                Please select a valid payment method.
            </div>
        <% } %>

        <div class="checkout-layout">

            <!-- Delivery Address -->

            <section class="checkout-card">

                <h2>Delivery Address</h2>

                <% if (user != null) { %>

                    <div class="delivery-details">

                        <p>
                            <strong>Name:</strong>
                            <%= user.getFullName() %>
                        </p>

                        <p>
                            <strong>Email:</strong>
                            <%= user.getEmail() %>
                        </p>

                        <p>
                            <strong>Phone:</strong>
                            <%= user.getPhone() %>
                        </p>

                        <p>
                            <strong>Address:</strong>
                            <%= user.getAddressLine1() %>

                            <% if (user.getAddressLine2() != null
                                    && !user.getAddressLine2().trim().isEmpty()) { %>

                                , <%= user.getAddressLine2() %>

                            <% } %>
                        </p>

                        <p>
                            <strong>City:</strong>
                            <%= user.getCity() %>
                        </p>

                        <p>
                            <strong>State:</strong>
                            <%= user.getState() %>
                        </p>

                        <p>
                            <strong>Postal Code:</strong>
                            <%= user.getPostalCode() %>
                        </p>

                    </div>

                    <p class="address-note">
                        Your registered address will be used for delivery.
                    </p>

                <% } %>

            </section>

            <!-- Order Summary -->

            <section class="checkout-card order-summary">

                <h2>Order Summary</h2>

                <div class="summary-row">
                    <span>Total Items</span>
                    <span><%= totalQuantity %></span>
                </div>

                <div class="summary-row">
                    <span>Subtotal</span>
                    <span>₹<%= cartTotal %></span>
                </div>

                <div class="summary-row">
                    <span>Delivery</span>
                    <span>Free</span>
                </div>

                <div class="summary-divider"></div>

                <div class="summary-row summary-total">
                    <span>Total Amount</span>
                    <span>₹<%= cartTotal %></span>
                </div>

                <form action="${pageContext.request.contextPath}/checkout"
                      method="post">

                    <h3>Payment Method</h3>

                    <label class="payment-option">

                        <input type="radio"
                               name="paymentMethod"
                               value="COD"
                               checked
                               required>

                        <span>Cash on Delivery (COD)</span>

                    </label>

                    <button type="submit"
                            class="place-order-btn">
                        Place Order
                    </button>

                </form>

                <a href="${pageContext.request.contextPath}/cart"
                   class="back-to-cart">
                    Back to Cart
                </a>

            </section>

        </div>

    </main>

    <%@ include file="partials/footer.jsp" %>

</body>
</html>
