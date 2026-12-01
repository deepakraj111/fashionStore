
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.fashionstore.model.Order" %>
<%@ page import="com.fashionstore.model.OrderItem" %>

<%
    Order order = (Order) request.getAttribute("order");

    @SuppressWarnings("unchecked")
    List<OrderItem> orderItems =
        (List<OrderItem>) request.getAttribute("orderItems");

    SimpleDateFormat dateFormat =
        new SimpleDateFormat("dd MMM yyyy, hh:mm a");

    BigDecimal totalAmount = order.getTotalAmount();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Order Details | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/order-details.css">
</head>

<body>

    <%@ include file="partials/navbar.jsp" %>

    <main class="order-details-container">

        <div class="order-details-heading">
            <h1>Order Details</h1>
            <p>Here are the details of your purchase.</p>
        </div>

        <section class="order-info-card">

            <div class="order-info-header">
                <div>
                    <span class="detail-label">Order ID</span>
                    <h2>#<%= order.getOrderId() %></h2>
                </div>

                <div>
                    <span class="detail-label">Order Date</span>
                    <p>
                        <%= order.getOrderDate() != null
                            ? dateFormat.format(order.getOrderDate())
                            : "N/A" %>
                    </p>
                </div>
            </div>

            <div class="order-info-grid">

                <div class="order-info-item">
                    <span class="detail-label">Order Status</span>
                    <strong><%= order.getOrderStatus() %></strong>
                </div>

                <div class="order-info-item">
                    <span class="detail-label">Payment Method</span>
                    <strong><%= order.getPaymentMethod() %></strong>
                </div>

                <div class="order-info-item">
                    <span class="detail-label">Payment Status</span>
                    <strong><%= order.getPaymentStatus() %></strong>
                </div>

            </div>

        </section>


        <section class="ordered-products-section">

            <h2>Ordered Products</h2>

            <% if (orderItems != null && !orderItems.isEmpty()) { %>

                <div class="ordered-products-list">

                    <% for (OrderItem item : orderItems) {

                        BigDecimal itemTotal =
                            item.getPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())
                            );
                    %>

                        <div class="ordered-product-card">

                            <div class="ordered-product-info">

                                <h3><%= item.getProductName() %></h3>

                                <p>
                                    Size:
                                    <%= item.getSize() != null
                                        ? item.getSize() : "N/A" %>
                                </p>

                                <p>
                                    Colour:
                                    <%= item.getColor() != null
                                        ? item.getColor() : "N/A" %>
                                </p>

                                <p>
                                    Quantity: <%= item.getQuantity() %>
                                </p>

                                <p>
                                    Price per item: ₹<%= item.getPrice() %>
                                </p>

                            </div>

                            <div class="ordered-product-total">
                                ₹<%= itemTotal %>
                            </div>

                        </div>

                    <% } %>

                </div>

            <% } else { %>

                <p>No products found for this order.</p>

            <% } %>

        </section>


        <section class="delivery-address-section">

            <h2>Delivery Address</h2>

            <div class="delivery-address-card">

                <p><%= order.getDeliveryAddress() %></p>

                <p>
                    <%= order.getDeliveryCity() %>,
                    <%= order.getDeliveryState() %>
                </p>

                <p>
                    Postal Code: <%= order.getDeliveryPostalCode() %>
                </p>

            </div>

        </section>


        <section class="order-total-section">

            <span>Total Order Amount</span>

            <strong>₹<%= totalAmount %></strong>

        </section>


        <div class="order-details-actions">

            <a href="${pageContext.request.contextPath}/my-orders"
               class="back-orders-btn">
                Back to My Orders
            </a>

            <a href="${pageContext.request.contextPath}/products"
               class="continue-shopping-btn">
                Continue Shopping
            </a>

        </div>

    </main>

    <%@ include file="partials/footer.jsp" %>

</body>
</html>
