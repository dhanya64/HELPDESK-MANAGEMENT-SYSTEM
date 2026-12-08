<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title><fmt:message key="page.assignedTickets" bundle="${msg}"/> | HelpDesk</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<header><div class="header-container"><div><div class="brand-title">TechNova Solutions Pvt. Ltd.</div><div class="brand-subtitle"><fmt:message key="engineer.workspace" bundle="${msg}"/></div></div><nav class="top-nav"><a class="nav-link" href="${pageContext.request.contextPath}/engineer/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/engineer/tickets"><fmt:message key="engineer.assignedTickets" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/engineer/notifications"><fmt:message key="nav.notifications" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/engineer/profile"><fmt:message key="nav.profile" bundle="${msg}"/></a><a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a></nav><%@ include file="/WEB-INF/views/common/language-selector.jspf" %></div></header>
<main class="dashboard-shell">
    <section class="panel-card"><div class="panel-header"><h1><fmt:message key="engineer.assignedTickets" bundle="${msg}"/></h1></div>
        <form method="get" action="${pageContext.request.contextPath}/engineer/tickets" class="filter-form">
            <label><fmt:message key="engineer.ticketSearch" bundle="${msg}"/> <input name="search" maxlength="255" value="${fn:escapeXml(ticketFilter.searchTerm)}"></label>
            <label><fmt:message key="common.status" bundle="${msg}"/> <select name="status"><option value=""><fmt:message key="engineer.allStatuses" bundle="${msg}"/></option><c:forEach var="value" items="${['NEW','OPEN','ASSIGNED','IN_PROGRESS','RESOLVED','CLOSED']}"><option value="${value}" ${ticketFilter.status eq value ? 'selected' : ''}><fmt:message key="ticket.${fn:toLowerCase(value)}" bundle="${msg}"/></option></c:forEach></select></label>
            <label><fmt:message key="common.priority" bundle="${msg}"/> <select name="priority"><option value=""><fmt:message key="engineer.allPriorities" bundle="${msg}"/></option><c:forEach var="value" items="${['LOW','MEDIUM','HIGH','CRITICAL']}"><option value="${value}" ${ticketFilter.priority eq value ? 'selected' : ''}><fmt:message key="ticket.${fn:toLowerCase(value)}" bundle="${msg}"/></option></c:forEach></select></label>
            <label><fmt:message key="common.category" bundle="${msg}"/> <select name="category"><option value=""><fmt:message key="engineer.allCategories" bundle="${msg}"/></option><c:forEach var="category" items="${ticketCategories}"><option value="${fn:escapeXml(category.code)}" ${ticketFilter.category eq category.code ? 'selected' : ''}><fmt:message key="category.${category.code}" bundle="${msg}"/></option></c:forEach></select></label>
            <button type="submit" class="btn btn-primary"><fmt:message key="engineer.applyFilters" bundle="${msg}"/></button>
        </form>
        <c:choose><c:when test="${not empty tickets}"><div class="table-scroll"><table class="data-table"><thead><tr><th><fmt:message key="common.id" bundle="${msg}"/></th><th><fmt:message key="common.subject" bundle="${msg}"/></th><th><fmt:message key="common.category" bundle="${msg}"/></th><th><fmt:message key="common.priority" bundle="${msg}"/></th><th><fmt:message key="common.status" bundle="${msg}"/></th><th><fmt:message key="customer.expectedResolution" bundle="${msg}"/></th><th><fmt:message key="common.actions" bundle="${msg}"/></th></tr></thead><tbody>
            <c:forEach var="ticket" items="${tickets}"><tr><td>#<c:out value="${ticket.id}"/></td><td><c:out value="${ticket.subject}"/></td><td><fmt:message key="category.${ticket.category}" bundle="${msg}"/></td><td><span class="status-pill priority-${fn:toLowerCase(ticket.priority)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.priority)}" bundle="${msg}"/></span></td><td><span class="status-pill status-${fn:toLowerCase(ticket.status)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.status)}" bundle="${msg}"/></span></td><td><c:out value="${ticket.expectedResolutionAt}"/> <c:if test="${ticket.overdue}"><span class="status-pill status-overdue"><fmt:message key="customer.overdue" bundle="${msg}"/></span></c:if></td><td><a href="${pageContext.request.contextPath}/engineer/tickets?ticketId=${ticket.id}"><fmt:message key="common.view" bundle="${msg}"/></a></td></tr></c:forEach>
        </tbody></table></div></c:when><c:otherwise><p class="empty-state"><fmt:message key="engineer.noMatchingTickets" bundle="${msg}"/></p></c:otherwise></c:choose>
    </section>
    <c:if test="${not empty ticketDetails}">
        <section class="panel-card"><div class="panel-header"><h2><fmt:message key="common.ticketId" bundle="${msg}"/> #<c:out value="${ticketDetails.ticket.id}"/>: <c:out value="${ticketDetails.ticket.subject}"/></h2></div>
            <c:if test="${param.updated eq 'true'}"><div class="alert alert-success"><fmt:message key="engineer.statusUpdated" bundle="${msg}"/></div></c:if>
            <c:if test="${param.estimateUpdated eq 'true'}"><div class="alert alert-success"><fmt:message key="engineer.estimateUpdated" bundle="${msg}"/></div></c:if>
            <div class="profile-details">
                <p><strong><fmt:message key="common.description" bundle="${msg}"/>:</strong><br><c:out value="${ticketDetails.ticket.description}"/></p>
                <p><strong><fmt:message key="common.priority" bundle="${msg}"/>:</strong> <span class="status-pill priority-${fn:toLowerCase(ticketDetails.ticket.priority)}"><fmt:message key="ticket.${fn:toLowerCase(ticketDetails.ticket.priority)}" bundle="${msg}"/></span></p>
                <p><strong><fmt:message key="common.category" bundle="${msg}"/>:</strong> <fmt:message key="category.${ticketDetails.ticket.category}" bundle="${msg}"/></p>
                <p><strong><fmt:message key="customer.location" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.ticket.location}"/></p>
                <c:if test="${not empty ticketDetails.ticket.otherCategoryDescription}"><p><strong><fmt:message key="customer.otherIssueDescription" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.ticket.otherCategoryDescription}"/></p></c:if>
                <p><strong><fmt:message key="common.status" bundle="${msg}"/>:</strong> <span class="status-pill status-${fn:toLowerCase(ticketDetails.ticket.status)}"><fmt:message key="ticket.${fn:toLowerCase(ticketDetails.ticket.status)}" bundle="${msg}"/></span> <c:if test="${ticketDetails.ticket.overdue}"><span class="status-pill status-overdue"><fmt:message key="customer.overdue" bundle="${msg}"/></span></c:if></p>
                <p><strong><fmt:message key="common.employee" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.customer.name}"/> (#<c:out value="${ticketDetails.ticket.customerId}"/>)</p>
                <p><strong><fmt:message key="common.email" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.customer.email}"/></p>
                <p><strong><fmt:message key="common.phone" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.customer.phone}"/></p>
                <p><strong><fmt:message key="common.created" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.ticket.createdAt}"/></p>
                <p><strong><fmt:message key="customer.estimatedTime" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.ticket.estimatedMinHours}"/>–<c:out value="${ticketDetails.ticket.estimatedMaxHours}"/> <fmt:message key="estimate.workingHours" bundle="${msg}"/></p>
                <p><strong><fmt:message key="customer.expectedResolution" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.ticket.expectedResolutionAt}"/></p>
                <p><strong><fmt:message key="customer.actualResolution" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.ticket.resolvedAt}"/></p>
                <p><strong><fmt:message key="common.lastUpdated" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.ticket.updatedAt}"/></p>
            </div>
            <c:if test="${not empty allowedStatuses}"><form method="post" action="${pageContext.request.contextPath}/engineer/ticket-status" class="inline-form">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}"><input type="hidden" name="ticketId" value="${fn:escapeXml(ticketDetails.ticket.id)}">
                <label for="ticket-status"><fmt:message key="engineer.updateStatus" bundle="${msg}"/></label><select id="ticket-status" name="status" required><option value=""><fmt:message key="engineer.selectStatus" bundle="${msg}"/></option><c:forEach var="status" items="${allowedStatuses}"><option value="${status}"><fmt:message key="ticket.${fn:toLowerCase(status)}" bundle="${msg}"/></option></c:forEach></select>
                <button class="btn btn-primary" type="submit"><fmt:message key="engineer.updateStatus" bundle="${msg}"/></button>
            </form></c:if>
            <form method="post" action="${pageContext.request.contextPath}/engineer/ticket-estimate" class="inline-form">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                <input type="hidden" name="ticketId" value="${fn:escapeXml(ticketDetails.ticket.id)}">
                <label for="min-hours"><fmt:message key="estimate.minimumHours" bundle="${msg}"/></label>
                <input id="min-hours" type="number" name="minHours" min="0.5" max="2000" step="0.5" value="${ticketDetails.ticket.estimatedMinHours}" required>
                <label for="max-hours"><fmt:message key="estimate.maximumHours" bundle="${msg}"/></label>
                <input id="max-hours" type="number" name="maxHours" min="0.5" max="2000" step="0.5" value="${ticketDetails.ticket.estimatedMaxHours}" required>
                <button class="btn btn-secondary" type="submit"><fmt:message key="engineer.updateEstimate" bundle="${msg}"/></button>
            </form>
            <c:if test="${param.commentAdded eq 'true'}"><div class="alert alert-success"><fmt:message key="engineer.updateAdded" bundle="${msg}"/></div></c:if>
            <form method="post" action="${pageContext.request.contextPath}/engineer/ticket-comments" class="ticket-form">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}"><input type="hidden" name="ticketId" value="${fn:escapeXml(ticketDetails.ticket.id)}">
                <div class="form-group"><label for="work-comment"><fmt:message key="engineer.addWorkUpdate" bundle="${msg}"/></label><textarea id="work-comment" name="comment" rows="4" maxlength="5000" required></textarea></div>
                <button class="btn btn-primary" type="submit"><fmt:message key="engineer.postUpdate" bundle="${msg}"/></button>
            </form>
            <h3><fmt:message key="engineer.activity" bundle="${msg}"/></h3><c:choose><c:when test="${not empty ticketDetails.comments}"><ul class="activity-list"><c:forEach var="comment" items="${ticketDetails.comments}"><li><strong><c:out value="${comment.authorName}"/></strong> — <c:out value="${comment.createdAt}"/><p><c:out value="${comment.comment}"/></p></li></c:forEach></ul></c:when><c:otherwise><p class="empty-state"><fmt:message key="common.noComments" bundle="${msg}"/></p></c:otherwise></c:choose>
            <p class="muted-note"><fmt:message key="engineer.activityNote" bundle="${msg}"/></p>
        </section>
    </c:if>
</main><footer><p><fmt:message key="common.footer" bundle="${msg}"/></p></footer></body></html>
