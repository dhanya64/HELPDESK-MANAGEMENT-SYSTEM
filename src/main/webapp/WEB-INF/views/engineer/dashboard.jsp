<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title><fmt:message key="page.engineerDashboard" bundle="${msg}"/> | HelpDesk</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body class="dashboard-layout engineer-dashboard">
<header class="app-sidebar"><div class="header-container"><div><div class="brand-title">TechNova Solutions Pvt. Ltd.</div><div class="brand-subtitle"><fmt:message key="engineer.workspace" bundle="${msg}"/></div></div>
    <fmt:message key="engineer.workspace" bundle="${msg}" var="engineerNavigationLabel"/>
    <nav class="top-nav" aria-label="${engineerNavigationLabel}">
        <a class="nav-link" href="${pageContext.request.contextPath}/engineer/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a>
        <a class="nav-link" href="${pageContext.request.contextPath}/engineer/tickets"><fmt:message key="engineer.assignedTickets" bundle="${msg}"/></a>
        <a class="nav-link" href="${pageContext.request.contextPath}/engineer/notifications"><fmt:message key="nav.notifications" bundle="${msg}"/></a>
        <a class="nav-link" href="${pageContext.request.contextPath}/engineer/profile"><fmt:message key="nav.profile" bundle="${msg}"/></a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a>
    </nav>
    <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
</div></header>
<div class="workspace-topbar">
    <div><p class="workspace-eyebrow"><fmt:message key="engineer.serviceOperations" bundle="${msg}"/></p><h1><fmt:message key="engineer.workspace" bundle="${msg}"/></h1></div>
    <div class="user-chip"><span class="user-avatar">E</span><span><strong><c:out value="${sessionScope.userName}"/></strong><small><fmt:message key="engineer.role" bundle="${msg}"/></small></span></div>
</div>
<main class="dashboard-shell">
    <section class="dashboard-welcome"><span class="company-badge"><fmt:message key="engineer.role" bundle="${msg}"/></span><h1 class="welcome-title"><fmt:message key="engineer.welcome" bundle="${msg}"/>, <c:out value="${engineerName}"/>.</h1><p class="welcome-description"><fmt:message key="engineer.workloadDescription" bundle="${msg}"/></p></section>
    <div class="dashboard-actions"><a class="btn btn-primary" href="${pageContext.request.contextPath}/engineer/tickets"><fmt:message key="engineer.assignedTickets" bundle="${msg}"/></a><a class="btn btn-secondary" href="${pageContext.request.contextPath}/engineer/notifications"><fmt:message key="nav.notifications" bundle="${msg}"/></a><a class="btn btn-secondary" href="${pageContext.request.contextPath}/engineer/profile"><fmt:message key="nav.profile" bundle="${msg}"/></a></div>
    <fmt:message key="engineer.assignedTickets" bundle="${msg}" var="assignedTicketsLabel"/>
    <section class="stats-grid" aria-label="${assignedTicketsLabel}">
        <div class="metric-card"><span class="metric-label"><fmt:message key="engineer.totalAssigned" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.totalAssigned}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="engineer.newAssigned" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.newOrAssigned}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="customer.inProgress" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.inProgress}"/></strong></div>
        <div class="metric-card"><span class="metric-label"><fmt:message key="customer.resolved" bundle="${msg}"/></span><strong class="metric-value"><c:out value="${dashboardStats.resolved}"/></strong></div>
    </section>
    <section class="panel-card"><div class="panel-header"><h2><fmt:message key="engineer.recentTickets" bundle="${msg}"/></h2><a class="btn btn-secondary small-btn" href="${pageContext.request.contextPath}/engineer/tickets"><fmt:message key="customer.viewAll" bundle="${msg}"/></a></div>
        <c:choose><c:when test="${not empty recentTickets}"><div class="table-scroll"><table class="data-table"><thead><tr><th><fmt:message key="common.id" bundle="${msg}"/></th><th><fmt:message key="common.subject" bundle="${msg}"/></th><th><fmt:message key="common.employee" bundle="${msg}"/></th><th><fmt:message key="common.priority" bundle="${msg}"/></th><th><fmt:message key="common.status" bundle="${msg}"/></th><th><fmt:message key="common.created" bundle="${msg}"/></th></tr></thead><tbody>
            <c:forEach var="ticket" items="${recentTickets}"><tr><td>#<c:out value="${ticket.id}"/></td><td><c:out value="${ticket.subject}"/></td><td><c:out value="${ticket.customerName}"/></td><td><span class="status-pill priority-${fn:toLowerCase(ticket.priority)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.priority)}" bundle="${msg}"/></span></td><td><span class="status-pill status-${fn:toLowerCase(ticket.status)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.status)}" bundle="${msg}"/></span></td><td><c:out value="${ticket.createdAt}"/></td></tr></c:forEach>
        </tbody></table></div></c:when><c:otherwise><p class="empty-state"><fmt:message key="engineer.noAssigned" bundle="${msg}"/></p></c:otherwise></c:choose>
    </section>
</main><footer><p><fmt:message key="common.footer" bundle="${msg}"/></p></footer></body></html>
