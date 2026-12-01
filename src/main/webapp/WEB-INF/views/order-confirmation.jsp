
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.fashionstore.model.Order" %>
<%@ page import="com.fashionstore.model.OrderItem" %>

<%
    Order order = (Order) request.getAttribute("order");

    @SuppressWarnings("unchecked")
    List<OrderItem> orderItems =
        (List<OrderItem>) request.getAttribute("orderItems");

    if (order == null || orderItems == null) {
        response.sendRedirect(
            request.getContextPath() + "/home"
        );
        return;
    }
%>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Order Confirmation | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/order-confirmation.css">
</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />

    <main class="confirmation-container">

        <div class="success-icon">&#10003;</div>

        <h1>Thank You for Your Order!</h1>

        <p class="success-message">
            Your order has been placed successfully.
        </p>

        <div class="order-info">
            <p>
                <strong>Order ID:</strong>
                #<%= order.getOrderId() %>
            </p>

            <p>
                <strong>Order Status:</strong>
                <%= order.getOrderStatus() %>
            </p>

            <p>
                <strong>Payment Method:</strong>
                <%= order.getPaymentMethod() %>
            </p>

            <p>
                <strong>Payment Status:</strong>
                <%= order.getPaymentStatus() %>
            </p>
        </div>

        <section class="confirmed-items">

            <h2>Order Summary</h2>

            <% for (OrderItem item : orderItems) { %>

                <div class="confirmed-item">

                    <div class="item-details">
                        <h3><%= item.getProductName() %></h3>

                        <p>
                            Size: <%= item.getSize() %>
                            |
                            Color: <%= item.getColor() %>
                        </p>

                        <p>
                            Quantity: <%= item.getQuantity() %>
                        </p>
                    </div>

                    <div class="item-price">
                        ₹<%= item.getPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity())) %>
                    </div>

                </div>

            <% } %>

        </section>

        <div class="order-total">
            <span>Total Amount</span>
            <strong>₹<%= order.getTotalAmount() %></strong>
        </div>

        <div class="confirmation-actions">

            <a href="${pageContext.request.contextPath}/products"
               class="continue-shopping-btn">
                Continue Shopping
            </a>

            <a href="${pageContext.request.contextPath}/home"
               class="home-btn">
                Back to Home
            </a>

        </div>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>
