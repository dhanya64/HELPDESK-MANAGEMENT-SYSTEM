<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="auth.createEmployee" bundle="${msg}"/> &mdash; <fmt:message key="home.itHelpdesk" bundle="${msg}"/></title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="auth.brand" bundle="${msg}"/></div>
            </div>
            <div>
                <a href="${pageContext.request.contextPath}/" class="btn btn-secondary"><fmt:message key="common.home" bundle="${msg}"/></a>
            </div>
            <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
        </div>
    </header>

    <main class="auth-layout">
        <section class="auth-aside">
            <span class="auth-aside-label"><fmt:message key="auth.serviceDesk" bundle="${msg}"/></span>
            <h1><fmt:message key="auth.registerHeading" bundle="${msg}"/></h1>
            <p><fmt:message key="auth.registerIntro" bundle="${msg}"/></p>
            <ul>
                <li><fmt:message key="auth.registerFeature1" bundle="${msg}"/></li>
                <li><fmt:message key="auth.registerFeature2" bundle="${msg}"/></li>
                <li><fmt:message key="auth.registerFeature3" bundle="${msg}"/></li>
            </ul>
        </section>
        <div class="auth-card">
            <div class="auth-header">
                <span class="company-badge"><fmt:message key="auth.newEmployee" bundle="${msg}"/></span>
                <h1 class="auth-title"><fmt:message key="auth.register" bundle="${msg}"/></h1>
                <p class="auth-subtitle"><fmt:message key="auth.registerSubtitle" bundle="${msg}"/></p>
            </div>

            <%-- Error Notification --%>
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error">
                    <c:choose>
                        <c:when test="${errorMessage eq 'Name is required.'}"><fmt:message key="validation.nameRequired" bundle="${msg}"/></c:when>
                        <c:when test="${errorMessage eq 'Email is required.'}"><fmt:message key="validation.emailRequired" bundle="${msg}"/></c:when>
                        <c:when test="${errorMessage eq 'Invalid email format.'}"><fmt:message key="validation.invalidEmail" bundle="${msg}"/></c:when>
                        <c:when test="${errorMessage eq 'Email is already registered.'}"><fmt:message key="validation.emailRegistered" bundle="${msg}"/></c:when>
                        <c:when test="${errorMessage eq 'Password cannot be empty.'}"><fmt:message key="validation.passwordRequired" bundle="${msg}"/></c:when>
                        <c:when test="${errorMessage eq 'Registration failed. Please try again.'}"><fmt:message key="auth.registrationFailed" bundle="${msg}"/></c:when>
                        <c:otherwise><fmt:message key="common.requestFailed" bundle="${msg}"/></c:otherwise>
                    </c:choose>
                </div>
            </c:if>
            <fmt:message key="auth.namePlaceholder" bundle="${msg}" var="namePlaceholder"/>
            <fmt:message key="auth.emailPlaceholder" bundle="${msg}" var="emailPlaceholder"/>
            <fmt:message key="auth.registerPasswordPlaceholder" bundle="${msg}" var="registerPasswordPlaceholder"/>
            <fmt:message key="auth.phonePlaceholder" bundle="${msg}" var="phonePlaceholder"/>

            <form action="${pageContext.request.contextPath}/register" method="post" autocomplete="off">
                <div class="form-group">
                    <label for="name"><fmt:message key="common.name" bundle="${msg}"/></label>
                    <input type="text"
                           id="name"
                           name="name"
                           class="form-control"
                           required
                           autofocus
                           placeholder="${namePlaceholder}"
                           value="${fn:escapeXml(enteredName)}">
                </div>

                <div class="form-group">
                    <label for="email"><fmt:message key="auth.registerEmail" bundle="${msg}"/></label>
                    <input type="email"
                           id="email"
                           name="email"
                           class="form-control"
                           required
                           placeholder="${emailPlaceholder}"
                           value="${fn:escapeXml(enteredEmail)}">
                </div>

                <div class="form-group">
                    <label for="password"><fmt:message key="common.password" bundle="${msg}"/></label>
                    <input type="password"
                           id="password"
                           name="password"
                           class="form-control"
                           required
                           placeholder="${registerPasswordPlaceholder}">
                </div>

                <div class="form-group">
                    <label for="phone"><fmt:message key="auth.phoneOptional" bundle="${msg}"/></label>
                    <input type="tel"
                           id="phone"
                           name="phone"
                           class="form-control"
                           placeholder="${phonePlaceholder}"
                           value="${fn:escapeXml(enteredPhone)}">
                </div>

                <div class="form-group" style="margin-top: 1.5rem;">
                    <button type="submit" class="btn btn-primary btn-block"><fmt:message key="auth.registerEmployee" bundle="${msg}"/></button>
                </div>
            </form>

            <div class="auth-footer">
                <fmt:message key="auth.alreadyRegistered" bundle="${msg}"/>
                <a href="${pageContext.request.contextPath}/login"><fmt:message key="auth.loginHere" bundle="${msg}"/></a>
            </div>
        </div>
    </main>

    <footer>
        <p><fmt:message key="common.enterpriseFooter" bundle="${msg}"/></p>
    </footer>
</body>
</html>
