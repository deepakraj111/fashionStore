<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Fashion Store | Discover Your Style</title>

    <!-- Common CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <!-- Homepage CSS -->
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/home.css">
</head>

<body>

    <!-- Announcement Bar -->
    <div class="announcement-bar">
        Free Shipping on Orders Above ₹999
    </div>

    <!-- Navigation Bar -->
    <jsp:include page="/WEB-INF/views/partials/navbar.jsp"/>

    <!-- Hero Section -->
    <section class="hero-section">
        <div class="hero-content">
            <p class="hero-subtitle">
                NEW SEASON COLLECTION
            </p>

            <h1>
                Style That Speaks
                <br>
                For You
            </h1>

            <p>
                Discover clothing that matches your everyday style.
                Explore our latest fashion collections.
            </p>

            <a href="${pageContext.request.contextPath}/products"
               class="shop-button">
                Shop Now
            </a>
        </div>
    </section>

    <!-- Category Section -->
    <section class="category-section">
        <h2>Shop By Category</h2>

        <p>
            Find your style from our latest collections.
        </p>

        <div class="category-grid">

            <!-- Men -->
            <a href="${pageContext.request.contextPath}/products?category=Men"
               class="category-card">
                <img src="${pageContext.request.contextPath}/assets/images/men-shirt.jpg"
                     alt="Men's collection"
                     class="category-image">
                <span class="category-name">Men</span>
            </a>

            <!-- Women -->
            <a href="${pageContext.request.contextPath}/products?category=Women"
               class="category-card">
                <img src="${pageContext.request.contextPath}/assets/images/women-dress.jpg"
                     alt="Women's collection"
                     class="category-image">
                <span class="category-name">Women</span>
            </a>

            <!-- Kids -->
            <a href="${pageContext.request.contextPath}/products?category=Kids"
               class="category-card">
                <img src="${pageContext.request.contextPath}/assets/images/kids-tshirt.jpg"
                     alt="Kids' collection"
                     class="category-image">
                <span class="category-name">Kids</span>
            </a>

            <!-- Footwear -->
            <a href="${pageContext.request.contextPath}/products?category=Footwear"
               class="category-card">
                <img src="${pageContext.request.contextPath}/assets/images/running-shoes.jpg"
                     alt="Footwear collection"
                     class="category-image">
                <span class="category-name">Footwear</span>
            </a>

            <!-- Accessories -->
            <a href="${pageContext.request.contextPath}/products?category=Accessories"
               class="category-card">
                <img src="${pageContext.request.contextPath}/assets/images/wallet.jpg"
                     alt="Accessories collection"
                     class="category-image">
                <span class="category-name">Accessories</span>
            </a>

        </div>
    </section>

    <!-- New Arrivals Section -->
    <section class="products-section">
        <h2>New Arrivals</h2>

        <p>
            Explore our latest fashion collection.
        </p>

        <!-- Display Database Error -->
        <c:if test="${not empty errorMessage}">
            <p class="error-message">
                <c:out value="${errorMessage}"/>
            </p>
        </c:if>

        <!-- Dynamic Products -->
        <div class="product-grid">
            <c:choose>
                <c:when test="${not empty products}">
                    <c:forEach var="product" items="${products}">
                        <div class="product-card">

                            <a href="${pageContext.request.contextPath}/product-details?id=${product.productId}">
                                <c:choose>
                                    <c:when test="${not empty product.imageUrl}">
                                        <img src="${pageContext.request.contextPath}/${product.imageUrl}"
                                             alt="${product.productName}">
                                    </c:when>

                                    <c:otherwise>
                                        <div class="product-placeholder">
                                            Image Not Available
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </a>

                            <div class="product-info">
                                <h3>
                                    <c:out value="${product.productName}"/>
                                </h3>

                                <p>
                                    <c:out value="${product.brand}"/>
                                </p>

                                <div class="product-price">
                                    ₹ <c:out value="${product.price}"/>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>

                <c:otherwise>
                    <p class="no-products">
                        No products are currently available.
                    </p>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- View All Products -->
        <a href="${pageContext.request.contextPath}/products"
           class="view-all-button">
            View All Products
        </a>
    </section>

    <!-- Footer -->
    <jsp:include page="/WEB-INF/views/partials/footer.jsp"/>

</body>
</html>