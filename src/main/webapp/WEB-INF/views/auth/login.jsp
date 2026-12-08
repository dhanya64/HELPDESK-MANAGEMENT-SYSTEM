<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="auth.login" bundle="${msg}"/> &mdash; <fmt:message key="home.itHelpdesk" bundle="${msg}"/></title>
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
            <h1><fmt:message key="auth.loginHeading" bundle="${msg}"/></h1>
            <p><fmt:message key="auth.loginIntro" bundle="${msg}"/></p>
            <ul>
                <li><fmt:message key="auth.loginFeature1" bundle="${msg}"/></li>
                <li><fmt:message key="auth.loginFeature2" bundle="${msg}"/></li>
                <li><fmt:message key="auth.loginFeature3" bundle="${msg}"/></li>
            </ul>
        </section>
        <div class="auth-card">
            <div class="auth-header">
                <span class="company-badge"><fmt:message key="auth.secureAccess" bundle="${msg}"/></span>
                <h1 class="auth-title"><fmt:message key="auth.login" bundle="${msg}"/></h1>
                <p class="auth-subtitle"><fmt:message key="auth.signInSubtitle" bundle="${msg}"/></p>
            </div>

            <%-- Success Notification from Registration or Logout --%>
            <c:if test="${param.registered eq 'true'}">
                <div class="alert alert-success">
                    <fmt:message key="auth.registerSuccess" bundle="${msg}"/>
                </div>
            </c:if>

            <c:if test="${param.loggedOut eq 'true'}">
                <div class="alert alert-success">
                    <fmt:message key="auth.logoutSuccess" bundle="${msg}"/>
                </div>
            </c:if>

            <c:if test="${param.authRequired eq 'true'}">
                <div class="alert alert-error">
                    <fmt:message key="auth.required" bundle="${msg}"/>
                </div>
            </c:if>

            <%-- Error Notification --%>
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error">
                    <c:choose>
                        <c:when test="${errorMessage eq 'Invalid email or password.'}"><fmt:message key="auth.invalidCredentials" bundle="${msg}"/></c:when>
                        <c:when test="${errorMessage eq 'This account is deactivated. Contact an administrator.'}"><fmt:message key="auth.accountDeactivated" bundle="${msg}"/></c:when>
                        <c:when test="${errorMessage eq 'An error occurred during login. Please try again.'}"><fmt:message key="auth.loginFailed" bundle="${msg}"/></c:when>
                        <c:otherwise><fmt:message key="common.requestFailed" bundle="${msg}"/></c:otherwise>
                    </c:choose>
                </div>
            </c:if>
            <fmt:message key="auth.passwordPlaceholder" bundle="${msg}" var="passwordPlaceholder"/>
            <fmt:message key="auth.emailPlaceholder" bundle="${msg}" var="emailPlaceholder"/>

            <form action="${pageContext.request.contextPath}/login" method="post" autocomplete="off">
                <div class="form-group">
                    <label for="email"><fmt:message key="common.email" bundle="${msg}"/></label>
                    <input type="email"
                           id="email"
                           name="email"
                           class="form-control"
                           required
                           autofocus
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
                           placeholder="${passwordPlaceholder}">
                </div>

                <div class="form-group" style="margin-top: 1.5rem;">
                    <button type="submit" class="btn btn-primary btn-block"><fmt:message key="auth.signIn" bundle="${msg}"/></button>
                </div>
            </form>

            <div class="auth-footer">
                <fmt:message key="auth.noAccount" bundle="${msg}"/>
                <a href="${pageContext.request.contextPath}/register"><fmt:message key="auth.createEmployee" bundle="${msg}"/></a>
            </div>
        </div>
    </main>

    <footer>
        <p><fmt:message key="common.enterpriseFooter" bundle="${msg}"/></p>
    </footer>
</body>
</html>
