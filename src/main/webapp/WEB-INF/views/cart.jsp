
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.fashionstore.model.CartItem" %>
<%@ page import="com.fashionstore.model.Product" %>
<%@ page import="com.fashionstore.model.ProductVariant" %>

<%
    List<CartItem> cartItems =
            (List<CartItem>) request.getAttribute("cartItems");

    Map<Integer, Product> productsById =
            (Map<Integer, Product>) request.getAttribute("productsById");

    Map<Integer, ProductVariant> variantsByCartItemId =
            (Map<Integer, ProductVariant>) request.getAttribute("variantsByCartItemId");

    BigDecimal cartTotal =
            (BigDecimal) request.getAttribute("cartTotal");

    Integer totalQuantity =
            (Integer) request.getAttribute("totalQuantity");

    String updateStatus = request.getParameter("updateStatus");
    String removeStatus = request.getParameter("removeStatus");
%>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Shopping Cart | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/cart.css">
</head>


<body>

    <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />

    <main class="cart-container">

        <h1 class="cart-heading">Shopping Cart</h1>

        <% if ("updated".equals(updateStatus)) { %>
            <p class="cart-success">Cart quantity updated successfully.</p>
        <% } else if ("stock".equals(updateStatus)) { %>
            <p class="cart-error">Requested quantity is not available in stock.</p>
        <% } else if ("invalid".equals(updateStatus)) { %>
            <p class="cart-error">Invalid cart update request.</p>
        <% } else if ("error".equals(updateStatus)) { %>
            <p class="cart-error">Unable to update your cart. Please try again.</p>
        <% } %>

        <% if ("removed".equals(removeStatus)) { %>
            <p class="cart-success">Product removed from your cart.</p>
        <% } else if ("invalid".equals(removeStatus)) { %>
            <p class="cart-error">Invalid cart item.</p>
        <% } else if ("error".equals(removeStatus)) { %>
            <p class="cart-error">Unable to remove the product. Please try again.</p>
        <% } %>

        <% if (cartItems == null || cartItems.isEmpty()) { %>

            <div class="empty-cart">
                <h2>Your cart is empty</h2>
                <p>You haven't added any products to your cart yet.</p>

                <a href="${pageContext.request.contextPath}/products"
                   class="continue-shopping-link">
                    Continue Shopping
                </a>
            </div>

        <% } else { %>

            <div class="cart-layout">

                <section class="cart-items-section">

                    <% for (CartItem item : cartItems) {

                        Product product =
                                productsById.get(item.getProductId());

                        ProductVariant variant =
                                variantsByCartItemId.get(item.getCartItemId());

                        if (product == null) {
                            continue;
                        }

                        BigDecimal itemPrice = product.getPrice();

                        if (variant != null && variant.getPrice() != null) {
                            itemPrice = variant.getPrice();
                        }

                        BigDecimal itemTotal =
                                itemPrice.multiply(
                                        BigDecimal.valueOf(item.getQuantity()));

                        int availableStock = item.getQuantity();

                        if (variant != null) {
                            availableStock = variant.getStockQuantity();
                        }
                    %>

                        <div class="cart-item">

                            <!-- Clickable Product Image -->
                            <div class="cart-item-image">

                                <a href="${pageContext.request.contextPath}/product-details?id=<%= product.getProductId() %>"
                                   style="display:block;">

                                    <img
                                        src="${pageContext.request.contextPath}/<%= product.getImageUrl() %>"
                                        alt="<%= product.getProductName() %>">

                                </a>

                            </div>

                            <div class="cart-item-details">

                                <!-- Clickable Product Name -->
                                <h3>
                                    <a href="${pageContext.request.contextPath}/product-details?id=<%= product.getProductId() %>"
                                       style="color:inherit; text-decoration:none;">

                                        <%= product.getProductName() %>

                                    </a>
                                </h3>

                                <p class="cart-item-brand">
                                    <%= product.getBrand() %>
                                </p>

                                <p>Size: <%= item.getSize() %></p>

                                <p>Colour: <%= item.getColor() %></p>

                                <p class="cart-item-price">
                                    Price: ₹<%= itemPrice %>
                                </p>

                                <!-- Quantity Controls -->
                                <form action="${pageContext.request.contextPath}/update-cart"
                                      method="post"
                                      class="quantity-form">

                                    <input type="hidden"
                                           name="cartItemId"
                                           value="<%= item.getCartItemId() %>">

                                    <button type="submit"
                                            name="quantity"
                                            value="<%= item.getQuantity() - 1 %>"
                                            class="quantity-btn"
                                            <%= item.getQuantity() <= 1 ? "disabled" : "" %>>
                                        −
                                    </button>

                                    <span class="quantity-value">
                                        <%= item.getQuantity() %>
                                    </span>

                                    <button type="submit"
                                            name="quantity"
                                            value="<%= item.getQuantity() + 1 %>"
                                            class="quantity-btn"
                                            <%= item.getQuantity() >= availableStock ? "disabled" : "" %>>
                                        +
                                    </button>

                                </form>

                                <!-- Remove Product -->
                                <form action="${pageContext.request.contextPath}/remove-cart-item"
                                      method="post"
                                      class="remove-cart-form">

                                    <input type="hidden"
                                           name="cartItemId"
                                           value="<%= item.getCartItemId() %>">

                                    <button type="submit"
                                            class="remove-cart-btn">
                                        Remove
                                    </button>

                                </form>

                            </div>

                            <div class="cart-item-total">
                                <p>Item Total</p>
                                <h3>₹<%= itemTotal %></h3>
                            </div>

                        </div>

                    <% } %>

                </section>

                <!-- Cart Summary -->
                <aside class="cart-summary">

                    <h2>Order Summary</h2>

                    <div class="summary-row">
                        <span>Total Items</span>
                        <span><%= totalQuantity != null ? totalQuantity : 0 %></span>
                    </div>

                    <div class="summary-row">
                        <span>Subtotal</span>
                        <span>₹<%= cartTotal != null ? cartTotal : BigDecimal.ZERO %></span>
                    </div>

                    <div class="summary-divider"></div>

                    <div class="summary-row summary-total">
                        <span>Total</span>
                        <span>₹<%= cartTotal != null ? cartTotal : BigDecimal.ZERO %></span>
                    </div>

                    <!-- Proceed to Checkout -->
                    <a href="${pageContext.request.contextPath}/checkout"
                       style="display:block; position:relative; z-index:9999;
                              cursor:pointer; pointer-events:auto;
                              background:green; color:white; padding:15px;
                              text-align:center;">
                        Proceed to Checkout
                    </a>

                    <a href="${pageContext.request.contextPath}/products"
                       class="continue-shopping-link">
                        Continue Shopping
                    </a>

                </aside>

            </div>

        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>
