<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.employeeDashboard" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="customer-dashboard">
    <fmt:message key="customer.portal" bundle="${msg}" var="employeeNavigationLabel"/>
    <aside class="customer-sidebar" aria-label="${employeeNavigationLabel}">
        <div class="header-container">
            <a class="customer-brand" href="${pageContext.request.contextPath}/employee/dashboard">
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="customer.portal" bundle="${msg}"/></div>
            </a>
            <nav class="customer-nav">
                <span class="customer-nav-label"><fmt:message key="customer.workspace" bundle="${msg}"/></span>
                <a class="customer-nav-link" href="${pageContext.request.contextPath}/employee/dashboard" aria-current="page"><span class="customer-nav-indicator" aria-hidden="true">01</span><fmt:message key="nav.dashboard" bundle="${msg}"/></a>
                <a class="customer-nav-link" href="${pageContext.request.contextPath}/employee/my-tickets"><span class="customer-nav-indicator" aria-hidden="true">02</span><fmt:message key="nav.myTickets" bundle="${msg}"/></a>
                <a class="customer-nav-link" href="${pageContext.request.contextPath}/employee/ai-assistant"><span class="customer-nav-indicator" aria-hidden="true">03</span><fmt:message key="nav.assistant" bundle="${msg}"/></a>
                <a class="customer-nav-link" href="${pageContext.request.contextPath}/employee/notifications"><span class="customer-nav-indicator" aria-hidden="true">04</span><span><fmt:message key="nav.notifications" bundle="${msg}"/></span><c:if test="${unreadNotificationCount > 0}"><span class="customer-notification-count"><c:out value="${unreadNotificationCount}" /></span></c:if></a>
                <a class="customer-nav-link" href="${pageContext.request.contextPath}/employee/profile"><span class="customer-nav-indicator" aria-hidden="true">05</span><fmt:message key="nav.profile" bundle="${msg}"/></a>
            </nav>
            <a class="customer-logout" href="${pageContext.request.contextPath}/logout"><span class="customer-nav-indicator" aria-hidden="true">↗</span><fmt:message key="nav.logout" bundle="${msg}"/></a>
        </div>
    </aside>

    <header class="customer-topbar">
        <div class="customer-page-heading">
            <p class="workspace-eyebrow"><fmt:message key="customer.portal" bundle="${msg}"/></p>
            <h1><fmt:message key="customer.welcome" bundle="${msg}"/>, <c:out value="${customerName != null ? customerName : sessionScope.userName}" />.</h1>
        </div>
        <div class="user-chip">
            <span class="user-avatar">C</span>
            <span><strong><c:out value="${sessionScope.userName}" /></strong><small><c:out value="${sessionScope.userEmail}" /></small></span>
        </div>
        <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
    </header>

    <main class="customer-dashboard-content">
        <c:if test="${param.notificationWarning eq 'true'}">
            <div class="alert alert-error" role="status">
                <fmt:message key="customer.notificationWarning" bundle="${msg}"/>
            </div>
        </c:if>
        <section class="customer-intro">
            <div>
                <span class="company-badge"><fmt:message key="customer.overview" bundle="${msg}"/></span>
                <h2><fmt:message key="customer.supportAtGlance" bundle="${msg}"/></h2>
                <p><fmt:message key="customer.supportDescription" bundle="${msg}"/></p>
            </div>
            <div class="customer-primary-actions">
                <a href="${pageContext.request.contextPath}/employee/create-ticket" class="btn btn-primary"><fmt:message key="customer.createTicket" bundle="${msg}"/></a>
                <a href="${pageContext.request.contextPath}/employee/my-tickets" class="btn btn-secondary"><fmt:message key="customer.viewTickets" bundle="${msg}"/></a>
            </div>
        </section>

        <fmt:message key="customer.ticketStatistics" bundle="${msg}" var="ticketStatisticsLabel"/>
        <section class="customer-stats-grid" aria-label="${ticketStatisticsLabel}">
            <div class="metric-card customer-metric-card">
                <span class="metric-label"><fmt:message key="customer.totalTickets" bundle="${msg}"/></span>
                <strong class="metric-value"><c:out value="${totalTickets}" /></strong>
                <span class="customer-metric-note"><fmt:message key="customer.allRequests" bundle="${msg}"/></span>
            </div>
            <div class="metric-card customer-metric-card">
                <span class="metric-label"><fmt:message key="customer.newTickets" bundle="${msg}"/></span>
                <strong class="metric-value"><c:out value="${newTickets}" /></strong>
                <span class="customer-metric-note"><fmt:message key="customer.awaitingSupport" bundle="${msg}"/></span>
            </div>
            <div class="metric-card customer-metric-card">
                <span class="metric-label"><fmt:message key="customer.inProgress" bundle="${msg}"/></span>
                <strong class="metric-value"><c:out value="${inProgressTickets}" /></strong>
                <span class="customer-metric-note"><fmt:message key="customer.beingWorked" bundle="${msg}"/></span>
            </div>
            <div class="metric-card customer-metric-card">
                <span class="metric-label"><fmt:message key="customer.resolved" bundle="${msg}"/></span>
                <strong class="metric-value"><c:out value="${resolvedTickets}" /></strong>
                <span class="customer-metric-note"><fmt:message key="customer.completedRequests" bundle="${msg}"/></span>
            </div>
        </section>

        <section class="panel-card customer-recent-panel">
            <div class="panel-header customer-recent-header">
                <div>
                    <span class="customer-section-kicker"><fmt:message key="customer.viewTickets" bundle="${msg}"/></span>
                    <h2><fmt:message key="customer.recentTickets" bundle="${msg}"/></h2>
                    <p class="customer-section-description"><fmt:message key="customer.recentDescription" bundle="${msg}"/></p>
                </div>
                <a href="${pageContext.request.contextPath}/employee/my-tickets" class="btn btn-secondary small-btn"><fmt:message key="customer.viewAll" bundle="${msg}"/></a>
            </div>

            <c:choose>
                <c:when test="${not empty recentTickets}">
                    <div class="table-scroll">
                    <table class="data-table customer-ticket-table">
                        <thead>
                            <tr>
                                <th><fmt:message key="common.ticketId" bundle="${msg}"/></th>
                                <th><fmt:message key="common.subject" bundle="${msg}"/></th>
                                <th><fmt:message key="common.category" bundle="${msg}"/></th>
                                <th><fmt:message key="common.priority" bundle="${msg}"/></th>
                                <th><fmt:message key="common.status" bundle="${msg}"/></th>
                                <th><fmt:message key="common.created" bundle="${msg}"/></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="ticket" items="${recentTickets}">
                                <tr>
                                    <td>#<c:out value="${ticket.id}" /></td>
                                    <td><c:out value="${ticket.subject}" /></td>
                                    <td><c:out value="${ticket.category}" /></td>
                                    <td>
                                        <span class="status-pill priority-${fn:toLowerCase(ticket.priority)}">
                                            <fmt:message key="ticket.${fn:toLowerCase(ticket.priority)}" bundle="${msg}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <span class="status-pill status-${fn:toLowerCase(ticket.status)}">
                                            <fmt:message key="ticket.${fn:toLowerCase(ticket.status)}" bundle="${msg}"/>
                                        </span>
                                    </td>
                                    <td><c:out value="${ticket.createdAt}" /></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                    </div>
                </c:when>
                <c:otherwise>
                    <p class="empty-state"><fmt:message key="customer.emptyTickets" bundle="${msg}"/></p>
                </c:otherwise>
            </c:choose>
        </section>
    </main>

    <footer>
        <p><fmt:message key="common.footer" bundle="${msg}"/></p>
    </footer>
</body>
</html>
