<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>403 <fmt:message key="page.forbidden" bundle="${msg}"/> &mdash; <fmt:message key="home.itHelpdesk" bundle="${msg}"/></title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="home.itHelpdesk" bundle="${msg}"/></div>
            </div>
            <div>
                <a href="${pageContext.request.contextPath}/" class="btn btn-secondary"><fmt:message key="common.home" bundle="${msg}"/></a>
            </div>
        </div>
    </header>

    <main>
        <div class="auth-card forbidden-card">
            <div class="error-code">
                403
            </div>
            <h1 class="auth-title error-heading"><fmt:message key="page.accessForbidden" bundle="${msg}"/></h1>
            <p class="welcome-description">
                <fmt:message key="error.forbiddenDescription" bundle="${msg}"/>
            </p>

            <c:if test="${not empty requiredRole}">
                <div class="alert alert-error forbidden-role">
                    <fmt:message key="error.requiredRole" bundle="${msg}"/>: <strong><fmt:message key="role.${fn:toLowerCase(requiredRole)}" bundle="${msg}"/></strong> &bull;
                    <fmt:message key="error.yourRole" bundle="${msg}"/>: <strong><fmt:message key="role.${fn:toLowerCase(actualRole)}" bundle="${msg}"/></strong>
                </div>
            </c:if>

            <div class="hero-actions">
                <c:choose>
                    <c:when test="${sessionScope.role eq 'ADMIN'}">
                        <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-primary"><fmt:message key="error.returnAdmin" bundle="${msg}"/></a>
                    </c:when>
                    <c:when test="${sessionScope.role eq 'ENGINEER'}">
                        <a href="${pageContext.request.contextPath}/engineer/dashboard" class="btn btn-primary"><fmt:message key="error.returnEngineer" bundle="${msg}"/></a>
                    </c:when>
                    <c:when test="${sessionScope.role eq 'EMPLOYEE'}">
                        <a href="${pageContext.request.contextPath}/employee/dashboard" class="btn btn-primary"><fmt:message key="error.returnEmployee" bundle="${msg}"/></a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary"><fmt:message key="error.goToLogin" bundle="${msg}"/></a>
                    </c:otherwise>
                </c:choose>
                <a href="${pageContext.request.contextPath}/" class="btn btn-secondary"><fmt:message key="common.home" bundle="${msg}"/></a>
            </div>
        </div>
    </main>

    <footer>
        <p><fmt:message key="common.enterpriseFooter" bundle="${msg}"/></p>
    </footer>
</body>
</html>
