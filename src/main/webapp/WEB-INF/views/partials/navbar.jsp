
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!-- Main Navigation Bar -->
<header class="main-header">

    <!-- Store Logo -->
    <div class="header-logo">
        <a href="${pageContext.request.contextPath}/home">
            FASHION<span>STORE</span>
        </a>
    </div>

    <!-- Navigation Links -->
    <nav class="main-navigation">
        <a href="${pageContext.request.contextPath}/home">Home</a>

        <a href="${pageContext.request.contextPath}/products?category=Men">
            Men
        </a>

        <a href="${pageContext.request.contextPath}/products?category=Women">
            Women
        </a>

        <a href="${pageContext.request.contextPath}/products?category=Kids">
            Kids
        </a>

        <a href="${pageContext.request.contextPath}/products?category=Footwear">
            Footwear
        </a>

        <a href="${pageContext.request.contextPath}/products?category=Accessories">
            Accessories
        </a>
    </nav>

    <!-- Header Actions -->
    <div class="header-actions">

        <!-- Product Search -->
        <form action="${pageContext.request.contextPath}/products"
              method="get"
              class="header-search">

            <input type="text"
                   name="search"
                   placeholder="Search products..."
                   aria-label="Search products">

            <button type="submit" aria-label="Search">
                &#128269;
            </button>
        </form>

        <!-- Account Section -->
        <%
            com.fashionstore.model.User loggedInUser =
                (com.fashionstore.model.User) session.getAttribute("loggedInUser");
        %>

        <% if (loggedInUser != null) { %>

            <span class="header-link">
                Welcome, <%= loggedInUser.getFullName() %>
            </span>

            <a href="${pageContext.request.contextPath}/logout"
               class="header-link">
                Logout
            </a>

        <% } else { %>

            <a href="${pageContext.request.contextPath}/login"
               class="header-link">
                Login
            </a>

            <a href="${pageContext.request.contextPath}/register"
               class="header-link">
                Register
            </a>

        <% } %>

        <!-- Shopping Cart -->
        <a href="${pageContext.request.contextPath}/cart"
           class="header-link cart-link">

            Cart

            <span class="cart-count">
                ${sessionScope.cartItemCount != null ? sessionScope.cartItemCount : 0}
            </span>
        </a>

    </div>

</header>
