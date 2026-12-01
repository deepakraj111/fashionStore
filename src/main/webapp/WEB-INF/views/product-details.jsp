
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${product.productName} | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/product-details.css">
</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />

    <main class="product-details-container">
        <div class="product-details">

            <!-- Product Images -->
            <section class="product-gallery">

                <div class="main-product-image">
                    <c:choose>
                        <c:when test="${not empty product.imageUrl}">
                            <img id="mainImage"
                                 src="${pageContext.request.contextPath}/${product.imageUrl}"
                                 alt="${product.productName}">
                        </c:when>

                        <c:when test="${not empty images}">
                            <img id="mainImage"
                                 src="${pageContext.request.contextPath}/${images[0].imageUrl}"
                                 alt="${product.productName}">
                        </c:when>

                        <c:otherwise>
                            <div class="image-placeholder">
                                Product Image
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <c:if test="${not empty product.imageUrl or not empty images}">
                    <div class="thumbnail-container">

                        <c:if test="${not empty product.imageUrl}">
                            <img class="product-thumbnail"
                                 src="${pageContext.request.contextPath}/${product.imageUrl}"
                                 alt="${product.productName}"
                                 onclick="changeMainImage(this.src)">
                        </c:if>

                        <c:if test="${not empty images}">
                            <c:forEach var="image" items="${images}">
                                <img class="product-thumbnail"
                                     src="${pageContext.request.contextPath}/${image.imageUrl}"
                                     alt="${product.productName}"
                                     onclick="changeMainImage(this.src)">
                            </c:forEach>
                        </c:if>

                    </div>
                </c:if>

            </section>

            <!-- Product Information -->
            <section class="product-information">

                <p class="product-brand">
                    <c:out value="${product.brand}" />
                </p>

                <h1>
                    <c:out value="${product.productName}" />
                </h1>

                <p class="product-category">
                    <c:out value="${product.category}" />
                </p>

                <div class="product-price">
                    ₹<c:out value="${product.price}" />
                </div>

                <div class="product-description">
                    <h3>Product Description</h3>
                    <p>
                        <c:out value="${product.description}" />
                    </p>
                </div>

                <!-- Product Variants and Add to Cart -->
                <div class="product-variants">

                    <h3>Available Sizes and Colours</h3>

                    <c:choose>

                        <c:when test="${not empty variants}">

                            <div class="variant-list">
                                <c:forEach var="variant" items="${variants}">

                                    <div class="variant-card">
                                        <p>
                                            <strong>Size:</strong>
                                            <c:out value="${variant.size}" />
                                        </p>

                                        <p>
                                            <strong>Colour:</strong>
                                            <c:out value="${variant.color}" />
                                        </p>

                                        <p>
                                            <strong>Stock:</strong>

                                            <c:choose>
                                                <c:when test="${variant.stockQuantity > 0}">
                                                    <span class="in-stock">
                                                        In Stock (${variant.stockQuantity})
                                                    </span>
                                                </c:when>

                                                <c:otherwise>
                                                    <span class="out-of-stock">
                                                        Out of Stock
                                                    </span>
                                                </c:otherwise>
                                            </c:choose>
                                        </p>

                                        <c:if test="${variant.price != null}">
                                            <p>
                                                <strong>Variant Price:</strong>
                                                ₹<c:out value="${variant.price}" />
                                            </p>
                                        </c:if>
                                    </div>

                                </c:forEach>
                            </div>

                            <!-- Add to Cart Form -->
                            <form action="${pageContext.request.contextPath}/add-to-cart"
                                  method="post"
                                  class="add-to-cart-form">

                                <input type="hidden"
                                       name="productId"
                                       value="${product.productId}">

                                <div class="variant-selection">
                                    <label for="variantSelection">
                                        Select Size and Colour
                                    </label>

                                    <select id="variantSelection"
                                            name="variantSelection"
                                            required>

                                        <option value="">
                                            Choose a size and colour
                                        </option>

                                        <c:forEach var="variant" items="${variants}">
                                            <c:if test="${variant.stockQuantity > 0}">
                                                <option value="${variant.size}::${variant.color}">
                                                    ${variant.size} - ${variant.color}
                                                    (Stock: ${variant.stockQuantity})
                                                </option>
                                            </c:if>
                                        </c:forEach>

                                    </select>
                                </div>

                                <div class="quantity-section">
                                    <label for="quantity">Quantity</label>

                                    <input type="number"
                                           id="quantity"
                                           name="quantity"
                                           value="1"
                                           min="1"
                                           required>
                                </div>

                                <button type="submit"
                                        class="add-to-cart-button">
                                    Add to Cart
                                </button>

                            </form>

                        </c:when>

                        <c:otherwise>
                            <p>No product variants available.</p>

                            <button type="button"
                                    class="add-to-cart-button"
                                    disabled>
                                Out of Stock
                            </button>
                        </c:otherwise>

                    </c:choose>

                </div>

            </section>

        </div>
    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

    <script>
        function changeMainImage(imageUrl) {
            document.getElementById("mainImage").src = imageUrl;
        }
    </script>

</body>
</html>
