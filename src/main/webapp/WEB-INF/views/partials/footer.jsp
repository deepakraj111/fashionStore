
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<footer class="main-footer">

    <div class="footer-container">

        <!-- Store Information -->
        <div class="footer-section footer-brand">

            <h2>FASHION<span>STORE</span></h2>

            <p>
                Discover your style with our latest fashion collections.
                Quality fashion for every occasion.
            </p>

        </div>

        <!-- Shopping Links -->
        <div class="footer-section">

            <h3>Shop</h3>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/products?category=Men">
                        Men
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?category=Women">
                        Women
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?category=Kids">
                        Kids
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products">
                        All Products
                    </a>
                </li>
            </ul>

        </div>

        <!-- Customer Account -->
        <div class="footer-section">

            <h3>My Account</h3>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/login">
                        Login
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/register">
                        Register
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/cart">
                        Shopping Cart
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/my-orders">
                        My Orders
                    </a>
                </li>
            </ul>

        </div>

    </div>

    <!-- Copyright -->
    <div class="footer-bottom">

        <p>
            &copy; 2026 Fashion Store. All Rights Reserved.
        </p>

    </div>

</footer>
