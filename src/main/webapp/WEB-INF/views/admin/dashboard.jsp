<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.adminDashboard" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="dashboard-layout admin-dashboard">
<header class="app-sidebar">
    <div class="header-container">
        <div><div class="brand-title">TechNova Solutions Pvt. Ltd.</div><div class="brand-subtitle"><fmt:message key="admin.workspace" bundle="${msg}"/></div></div>
        <fmt:message key="admin.workspace" bundle="${msg}" var="adminNavigationLabel"/>
        <nav class="top-nav" aria-label="${adminNavigationLabel}">
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/users"><fmt:message key="nav.users" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/tickets"><fmt:message key="nav.tickets" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/assign-tickets"><fmt:message key="nav.assignments" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/reports"><fmt:message key="nav.reports" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/notifications"><fmt:message key="nav.notifications" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/profile"><fmt:message key="nav.profile" bundle="${msg}"/></a>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a>
        <a class="nav-link" href="${pageContext.request.contextPath}/admin/ticket-categories"><fmt:message key="admin.configureCategories" bundle="${msg}"/></a></nav>
        <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
    </div>
</header>
<div class="workspace-topbar">
    <div><p class="workspace-eyebrow"><fmt:message key="admin.workspace" bundle="${msg}"/></p><h1><fmt:message key="admin.systemDashboard" bundle="${msg}"/></h1></div>
    <div class="user-chip"><span class="user-avatar">A</span><span><strong><c:out value="${sessionScope.userName}"/></strong><small><fmt:message key="common.administrator" bundle="${msg}"/></small></span></div>
</div>
<main class="admin-shell">
    <section class="dashboard-welcome">
        <span class="company-badge"><fmt:message key="admin.dashboard" bundle="${msg}"/></span>
        <h1 class="welcome-title"><fmt:message key="admin.welcome" bundle="${msg}"/>, <c:out value="${adminName}" />.</h1>
        <p class="welcome-description"><fmt:message key="admin.activity" bundle="${msg}"/></p>
    </section>
    <fmt:message key="admin.systemStatistics" bundle="${msg}" var="systemStatisticsLabel"/>
    <section class="stats-grid admin-stats" aria-label="${systemStatisticsLabel}">
        <div class="metric-card"><span class="metric-label"><fmt:message key="admin.customers" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.totalEmployees}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="admin.engineers" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.totalEngineers}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="admin.allTickets" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.totalTickets}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="ticket.new" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.newTickets}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="ticket.assigned" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.assignedTickets}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="customer.inProgress" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.inProgressTickets}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="customer.resolved" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.resolvedTickets}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="ticket.closed" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.closedTickets}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="admin.critical" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.criticalTickets}"/></strong></div>
    </section>
    <c:if test="${not empty overdueTickets}">
        <section class="panel-card">
            <div class="panel-header"><h2><fmt:message key="admin.overdueTickets" bundle="${msg}"/> (<c:out value="${fn:length(overdueTickets)}"/>)</h2></div>
            <div class="table-scroll"><table class="data-table">
                <thead><tr><th><fmt:message key="common.ticketId" bundle="${msg}"/></th><th><fmt:message key="common.subject" bundle="${msg}"/></th><th><fmt:message key="common.employee" bundle="${msg}"/></th><th><fmt:message key="common.status" bundle="${msg}"/></th><th><fmt:message key="customer.expectedResolution" bundle="${msg}"/></th></tr></thead>
                <tbody><c:forEach var="ticket" items="${overdueTickets}"><tr>
                    <td>#<c:out value="${ticket.id}"/></td><td><c:out value="${ticket.subject}"/></td>
                    <td><c:out value="${ticket.customerId}"/></td>
                    <td><fmt:message key="ticket.${fn:toLowerCase(ticket.status)}" bundle="${msg}"/></td>
                    <td><c:out value="${ticket.expectedResolutionAt}"/></td>
                </tr></c:forEach></tbody>
            </table></div>
        </section>
    </c:if>
    <section class="panel-card">
        <div class="panel-header"><h2><fmt:message key="admin.recentTickets" bundle="${msg}"/></h2><a class="btn btn-secondary small-btn" href="${pageContext.request.contextPath}/admin/tickets"><fmt:message key="admin.manageTickets" bundle="${msg}"/></a></div>
        <c:choose><c:when test="${not empty recentTickets}">
            <table class="data-table"><thead><tr><th><fmt:message key="common.id" bundle="${msg}"/></th><th><fmt:message key="common.subject" bundle="${msg}"/></th><th><fmt:message key="common.employee" bundle="${msg}"/></th><th><fmt:message key="common.engineer" bundle="${msg}"/></th><th><fmt:message key="common.priority" bundle="${msg}"/></th><th><fmt:message key="common.status" bundle="${msg}"/></th><th><fmt:message key="common.created" bundle="${msg}"/></th></tr></thead>
                <tbody><c:forEach var="ticket" items="${recentTickets}"><tr>
                    <td>#<c:out value="${ticket.id}"/></td><td><c:out value="${ticket.subject}"/></td>
                    <td><c:out value="${ticket.customerName}"/></td><td><c:out value="${ticket.engineerName}"/></td>
                    <td><span class="status-pill priority-${fn:toLowerCase(ticket.priority)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.priority)}" bundle="${msg}"/></span></td><td><span class="status-pill status-${fn:toLowerCase(ticket.status)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.status)}" bundle="${msg}"/></span></td><td><c:out value="${ticket.createdAt}"/></td>
                </tr></c:forEach></tbody>
            </table>
        </c:when><c:otherwise><p class="empty-state"><fmt:message key="admin.noTickets" bundle="${msg}"/></p></c:otherwise></c:choose>
    </section>
    <section class="panel-card">
        <div class="panel-header"><h2><fmt:message key="admin.engineerWorkload" bundle="${msg}"/></h2></div>
        <c:choose><c:when test="${not empty engineerWorkload}">
            <table class="data-table"><thead><tr><th><fmt:message key="common.engineer" bundle="${msg}"/></th><th><fmt:message key="admin.assignedTickets" bundle="${msg}"/></th></tr></thead>
                <tbody><c:forEach var="engineer" items="${engineerWorkload}"><tr><td><c:out value="${engineer.engineerName}"/></td><td><c:out value="${engineer.assignedTickets}"/></td></tr></c:forEach></tbody>
            </table>
        </c:when><c:otherwise><p class="empty-state"><fmt:message key="admin.noEngineers" bundle="${msg}"/></p></c:otherwise></c:choose>
    </section>
</main>
<footer><p><fmt:message key="common.footer" bundle="${msg}"/></p></footer>
</body>
</html>
