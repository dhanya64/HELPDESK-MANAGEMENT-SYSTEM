<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="home.title" bundle="${msg}"/></title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="home.tagline" bundle="${msg}"/></div>
            </div>
            <div>
                <c:choose>
                    <c:when test="${not empty sessionScope.userId}">
                        <a href="${pageContext.request.contextPath}/logout" class="btn btn-secondary"><fmt:message key="nav.logout" bundle="${msg}"/> (<c:out value="${sessionScope.userName}" />)</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary" style="margin-right: 0.5rem;"><fmt:message key="auth.login" bundle="${msg}"/></a>
                        <a href="${pageContext.request.contextPath}/register" class="btn btn-secondary"><fmt:message key="auth.register" bundle="${msg}"/></a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </header>

    <main>
        <div class="welcome-card">
            <span class="company-badge"><fmt:message key="home.enterprise" bundle="${msg}"/></span>
            <h1 class="welcome-title"><fmt:message key="home.welcome" bundle="${msg}"/></h1>
            <p class="welcome-description"><fmt:message key="home.description" bundle="${msg}"/></p>

            <div class="hero-actions">
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary"><fmt:message key="home.loginPortal" bundle="${msg}"/></a>
                <a href="${pageContext.request.contextPath}/register" class="btn btn-secondary"><fmt:message key="home.registerCustomer" bundle="${msg}"/></a>
            </div>

            <div class="spec-grid">
                <div class="spec-item">
                    <span class="spec-label"><fmt:message key="home.customerSupport" bundle="${msg}"/></span>
                    <span class="spec-value"><fmt:message key="home.supportHours" bundle="${msg}"/></span>
                </div>
                <div class="spec-item">
                    <span class="spec-label"><fmt:message key="home.security" bundle="${msg}"/></span>
                    <span class="spec-value">Salted SHA-256</span>
                </div>
                <div class="spec-item">
                    <span class="spec-label"><fmt:message key="home.architecture" bundle="${msg}"/></span>
                    <span class="spec-value">Java 17 / Servlet</span>
                </div>
                <div class="spec-item">
                    <span class="spec-label"><fmt:message key="home.database" bundle="${msg}"/></span>
                    <span class="spec-value">MySQL 8.4 JDBC</span>
                </div>
            </div>
        </div>
    </main>

    <footer>
        <p>&copy; <fmt:message key="common.footer" bundle="${msg}"/></p>
    </footer>
</body>
</html>
