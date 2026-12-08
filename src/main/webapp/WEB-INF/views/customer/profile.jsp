<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.profile" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="customer.profile" bundle="${msg}"/></div>
            </div>
            <fmt:message key="common.navigation" bundle="${msg}" var="navigationLabel"/>
            <nav class="top-nav" aria-label="${navigationLabel}">
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a>
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/my-tickets"><fmt:message key="nav.myTickets" bundle="${msg}"/></a>
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/ai-assistant"><fmt:message key="nav.assistant" bundle="${msg}"/></a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a>
            </nav>
            <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
        </div>
    </header>

    <main class="dashboard-shell">
        <section class="panel-card wide-panel">
            <div class="panel-header">
                <h2><fmt:message key="profile.title" bundle="${msg}"/></h2>
                <a href="${pageContext.request.contextPath}/employee/dashboard" class="btn btn-secondary small-btn"><fmt:message key="common.backDashboard" bundle="${msg}"/></a>
            </div>

            <c:if test="${not empty successMessage}">
                <div class="alert alert-success"><%@ include file="/WEB-INF/views/common/alert-message.jspf" %></div>
            </c:if>
            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error"><%@ include file="/WEB-INF/views/common/alert-message.jspf" %></div>
            </c:if>
            <fmt:message key="profile.phonePlaceholder" bundle="${msg}" var="phonePlaceholder"/>

            <div class="profile-details">
                <p><strong><fmt:message key="profile.name" bundle="${msg}"/>:</strong> <c:out value="${profileUser.name != null ? profileUser.name : sessionScope.userName}" /></p>
                <p><strong><fmt:message key="profile.email" bundle="${msg}"/>:</strong> <c:out value="${profileUser.email != null ? profileUser.email : sessionScope.userEmail}" /></p>
                <p><strong><fmt:message key="profile.role" bundle="${msg}"/>:</strong> <c:out value="${profileUser.role != null ? profileUser.role : sessionScope.role}" /></p>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/employee/profile" class="ticket-form">
                <div class="form-group">
                    <label for="name"><fmt:message key="common.name" bundle="${msg}"/></label>
                    <input id="name" name="name" type="text" class="form-control" value="${profileUser.name != null ? profileUser.name : sessionScope.userName}" required>
                </div>

                <div class="form-group">
                    <label for="phone"><fmt:message key="common.phone" bundle="${msg}"/></label>
                    <input id="phone" name="phone" type="text" class="form-control" value="${profileUser.phone != null ? profileUser.phone : ''}" placeholder="${phonePlaceholder}">
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-primary"><fmt:message key="common.save" bundle="${msg}"/></button>
                    <a href="${pageContext.request.contextPath}/employee/dashboard" class="btn btn-secondary"><fmt:message key="common.cancel" bundle="${msg}"/></a>
                </div>
            </form>
        </section>
    </main>

    <footer>
        <p><fmt:message key="common.footer" bundle="${msg}"/></p>
    </footer>
</body>
</html>
