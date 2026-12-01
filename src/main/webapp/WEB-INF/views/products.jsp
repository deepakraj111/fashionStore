

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Products | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/product-listing.css">
</head>

<body>

    <!-- Announcement Bar -->
    <div class="announcement-bar">
        Free Shipping on Orders Above ₹999
    </div>

    <!-- Navbar -->
    <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />

    <!-- Product Listing Header -->
    <section class="listing-header">
        <c:choose>
            <c:when test="${not empty search}">
                <h1>Search Results</h1>
                <p>Showing results for:
                    <strong><c:out value="${search}" /></strong>
                </p>
            </c:when>

            <c:when test="${not empty selectedCategory}">
                <h1><c:out value="${selectedCategory}" /> Collection</h1>
                <p>Explore our latest
                    <c:out value="${selectedCategory}" /> collection.
                </p>
            </c:when>

            <c:otherwise>
                <h1>Our Collection</h1>
                <p>Discover your style with our latest fashion collection.</p>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- Main Product Listing -->
    <section class="product-listing-container">

        <!-- Listing Topbar -->
        <div class="listing-topbar">
            <div>
                <h2>
                    <c:choose>
                        <c:when test="${not empty search}">Search Results</c:when>
                        <c:when test="${not empty selectedCategory}">
                            <c:out value="${selectedCategory}" /> Products
                        </c:when>
                        <c:otherwise>All Products</c:otherwise>
                    </c:choose>
                </h2>

                <p>
                    <c:out value="${totalProducts}" /> products available
                </p>
            </div>
        </div>

        <!-- Filter Form -->
        <form action="${pageContext.request.contextPath}/products"
              method="get" class="filter-form">

            <input type="hidden" name="search" value="${search}">

            <div class="filter-group">
                <label for="category">Category</label>
                <select name="category" id="category">
                    <option value="">All Categories</option>
                    <option value="Men" ${selectedCategory == 'Men' ? 'selected' : ''}>Men</option>
                    <option value="Women" ${selectedCategory == 'Women' ? 'selected' : ''}>Women</option>
                    <option value="Kids" ${selectedCategory == 'Kids' ? 'selected' : ''}>Kids</option>
                    <option value="Footwear" ${selectedCategory == 'Footwear' ? 'selected' : ''}>Footwear</option>
                    <option value="Ethnic Wear" ${selectedCategory == 'Ethnic Wear' ? 'selected' : ''}>Ethnic Wear</option>
                    <option value="Accessories" ${selectedCategory == 'Accessories' ? 'selected' : ''}>Accessories</option>
                    <option value="Sportswear" ${selectedCategory == 'Sportswear' ? 'selected' : ''}>Sportswear</option>
                </select>
            </div>

            <div class="filter-group">
                <label for="brand">Brand</label>
                <input type="text" name="brand" id="brand"
                       placeholder="Enter brand"
                       value="<c:out value='${selectedBrand}' />">
            </div>

            <div class="filter-group">
                <label for="minPrice">Minimum Price (₹)</label>
                <input type="number" name="minPrice" id="minPrice"
                       min="0" step="0.01"
                       placeholder="Min price"
                       value="${minPrice}">
            </div>

            <div class="filter-group">
                <label for="maxPrice">Maximum Price (₹)</label>
                <input type="number" name="maxPrice" id="maxPrice"
                       min="0" step="0.01"
                       placeholder="Max price"
                       value="${maxPrice}">
            </div>

            <div class="filter-group">
                <label for="size">Size</label>
                <input type="text" name="size" id="size"
                       placeholder="e.g. M, L, XL"
                       value="<c:out value='${selectedSize}' />">
            </div>

            <div class="filter-group">
                <label for="color">Colour</label>
                <input type="text" name="color" id="color"
                       placeholder="Enter colour"
                       value="<c:out value='${selectedColor}' />">
            </div>

            <div class="filter-group">
                <label for="sortBy">Sort By</label>
                <select name="sortBy" id="sortBy">
                    <option value="">Default</option>
                    <option value="price-low-to-high"
                        ${selectedSort == 'price-low-to-high' ? 'selected' : ''}>
                        Price: Low to High
                    </option>
                    <option value="price-high-to-low"
                        ${selectedSort == 'price-high-to-low' ? 'selected' : ''}>
                        Price: High to Low
                    </option>
                    <option value="newest"
                        ${selectedSort == 'newest' ? 'selected' : ''}>
                        Newest First
                    </option>
                </select>
            </div>

            <div class="filter-actions">
                <button type="submit" class="filter-button">Apply Filters</button>
                <a href="${pageContext.request.contextPath}/products"
                   class="clear-filter-button">Clear Filters</a>
            </div>

        </form>

        <!-- Error Message -->
        <c:if test="${not empty errorMessage}">
            <p class="error-message">
                <c:out value="${errorMessage}" />
            </p>
        </c:if>

        <!-- Product Grid -->
        <div class="product-grid">
            <c:choose>
                <c:when test="${not empty products}">
                    <c:forEach var="product" items="${products}">
                        <div class="product-card">

                            <a href="${pageContext.request.contextPath}/product-details?id=${product.productId}">
                                <c:choose>
                                    <c:when test="${not empty product.imageUrl}">
                                        <img
                                            src="${pageContext.request.contextPath}/${product.imageUrl}"
                                            alt="<c:out value='${product.productName}' />">
                                    </c:when>

                                    <c:otherwise>
                                        <div class="product-placeholder">
                                            Image Not Available
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </a>

                            <div class="product-info">
                                <p class="product-brand">
                                    <c:out value="${product.brand}" />
                                </p>

                                <h3>
                                    <c:out value="${product.productName}" />
                                </h3>

                                <div class="product-price">
                                    ₹ <c:out value="${product.price}" />
                                </div>
                            </div>

                        </div>
                    </c:forEach>
                </c:when>

                <c:otherwise>
                    <p class="no-products">
                        No products found. Please try another search or filter.
                    </p>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Pagination -->
        <c:if test="${totalPages > 1}">
            <div class="pagination">

                <c:if test="${currentPage > 1}">
                    <c:url var="previousUrl" value="/products">
                        <c:param name="page" value="${currentPage - 1}" />
                        <c:param name="search" value="${search}" />
                        <c:param name="category" value="${selectedCategory}" />
                        <c:param name="brand" value="${selectedBrand}" />
                        <c:param name="minPrice" value="${minPrice}" />
                        <c:param name="maxPrice" value="${maxPrice}" />
                        <c:param name="size" value="${selectedSize}" />
                        <c:param name="color" value="${selectedColor}" />
                        <c:param name="sortBy" value="${selectedSort}" />
                    </c:url>

                    <a href="${pageContext.request.contextPath}${previousUrl}">
                        Previous
                    </a>
                </c:if>

                <c:forEach begin="1" end="${totalPages}" var="page">
                    <c:url var="pageUrl" value="/products">
                        <c:param name="page" value="${page}" />
                        <c:param name="search" value="${search}" />
                        <c:param name="category" value="${selectedCategory}" />
                        <c:param name="brand" value="${selectedBrand}" />
                        <c:param name="minPrice" value="${minPrice}" />
                        <c:param name="maxPrice" value="${maxPrice}" />
                        <c:param name="size" value="${selectedSize}" />
                        <c:param name="color" value="${selectedColor}" />
                        <c:param name="sortBy" value="${selectedSort}" />
                    </c:url>

                    <a href="${pageContext.request.contextPath}${pageUrl}"
                       class="${page == currentPage ? 'active' : ''}">
                        <c:out value="${page}" />
                    </a>
                </c:forEach>

                <c:if test="${currentPage < totalPages}">
                    <c:url var="nextUrl" value="/products">
                        <c:param name="page" value="${currentPage + 1}" />
                        <c:param name="search" value="${search}" />
                        <c:param name="category" value="${selectedCategory}" />
                        <c:param name="brand" value="${selectedBrand}" />
                        <c:param name="minPrice" value="${minPrice}" />
                        <c:param name="maxPrice" value="${maxPrice}" />
                        <c:param name="size" value="${selectedSize}" />
                        <c:param name="color" value="${selectedColor}" />
                        <c:param name="sortBy" value="${selectedSort}" />
                    </c:url>

                    <a href="${pageContext.request.contextPath}${nextUrl}">
                        Next
                    </a>
                </c:if>

            </div>
        </c:if>

    </section>

    <!-- Footer -->
    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>
