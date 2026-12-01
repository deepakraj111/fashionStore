
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="com.fashionstore.model.Order" %>

<%
    @SuppressWarnings("unchecked")
    List<Order> orders =
        (List<Order>) request.getAttribute("orders");

    SimpleDateFormat dateFormat =
        new SimpleDateFormat("dd MMM yyyy, hh:mm a");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Orders | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/order-history.css">
</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />

    <main class="order-history-container">

        <h1 class="order-history-heading">My Orders</h1>

        <p class="order-history-subtitle">
            View and track your previous purchases.
        </p>

        <% if (orders == null || orders.isEmpty()) { %>

            <div class="empty-orders">
                <h2>No Orders Yet</h2>

                <p>
                    You haven't placed any orders yet.
                    Start shopping to see your orders here.
                </p>

                <a href="${pageContext.request.contextPath}/products"
                   class="shop-now-btn">
                    Start Shopping
                </a>
            </div>

        <% } else { %>

            <div class="orders-list">

                <% for (Order order : orders) { %>

                    <div class="order-card">

                        <div class="order-card-header">

                            <div>
                                <span class="order-label">Order ID</span>
                                <h3>#<%= order.getOrderId() %></h3>
                            </div>

                            <div>
                                <span class="order-label">Order Date</span>
                                <p>
                                    <%= order.getOrderDate() != null
                                        ? dateFormat.format(order.getOrderDate())
                                        : "N/A" %>
                                </p>
                            </div>

                        </div>

                        <div class="order-card-details">

                            <div>
                                <span class="order-label">Total Amount</span>
                                <strong>
                                    ₹<%= order.getTotalAmount() %>
                                </strong>
                            </div>

                            <div>
                                <span class="order-label">Order Status</span>
                                <span class="order-status">
                                    <%= order.getOrderStatus() %>
                                </span>
                            </div>

                            <div>
                                <span class="order-label">Payment Method</span>
                                <p><%= order.getPaymentMethod() %></p>
                            </div>

                            <div>
                                <span class="order-label">Payment Status</span>
                                <p><%= order.getPaymentStatus() %></p>
                            </div>

                        </div>

                        <div class="order-card-footer">

                            <a href="${pageContext.request.contextPath}/order-details?id=<%= order.getOrderId() %>"
                               class="view-order-btn">
                                View Order Details
                            </a>

                        </div>

                    </div>

                <% } %>

            </div>

        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>
