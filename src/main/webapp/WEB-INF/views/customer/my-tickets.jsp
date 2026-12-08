<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.myTickets" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="nav.myTickets" bundle="${msg}"/></div>
            </div>
            <fmt:message key="common.navigation" bundle="${msg}" var="navigationLabel"/>
            <nav class="top-nav" aria-label="${navigationLabel}">
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a>
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/create-ticket"><fmt:message key="customer.createTicket" bundle="${msg}"/></a>
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/ai-assistant"><fmt:message key="nav.assistant" bundle="${msg}"/></a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a>
            </nav>
            <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
        </div>
    </header>

    <main class="dashboard-shell">
        <section class="panel-card">
            <div class="panel-header">
                <h2><fmt:message key="nav.myTickets" bundle="${msg}"/></h2>
                <a href="${pageContext.request.contextPath}/employee/create-ticket" class="btn btn-primary small-btn"><fmt:message key="customer.createTicket" bundle="${msg}"/></a>
            </div>

            <c:choose>
                <c:when test="${not empty tickets}">
                    <div class="table-scroll"><table class="data-table">
                        <thead>
                            <tr>
                                <th><fmt:message key="common.id" bundle="${msg}"/></th>
                                <th><fmt:message key="common.subject" bundle="${msg}"/></th>
                                <th><fmt:message key="common.category" bundle="${msg}"/></th>
                                <th><fmt:message key="common.priority" bundle="${msg}"/></th>
                                <th><fmt:message key="common.status" bundle="${msg}"/></th>
                                <th><fmt:message key="common.created" bundle="${msg}"/></th>
                                <th><fmt:message key="customer.estimatedTime" bundle="${msg}"/></th>
                                <th><fmt:message key="customer.expectedResolution" bundle="${msg}"/></th>
                                <th><fmt:message key="customer.actualResolution" bundle="${msg}"/></th>
                                <th><fmt:message key="common.actions" bundle="${msg}"/></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="ticket" items="${tickets}">
                                <tr>
                                    <td>#<c:out value="${ticket.id}" /></td>
                                    <td><c:out value="${ticket.subject}" /></td>
                                    <td><fmt:message key="category.${ticket.category}" bundle="${msg}"/></td>
                                    <td><span class="status-pill priority-${fn:toLowerCase(ticket.priority)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.priority)}" bundle="${msg}"/></span></td>
                                    <td><span class="status-pill status-${fn:toLowerCase(ticket.status)}"><fmt:message key="ticket.${fn:toLowerCase(ticket.status)}" bundle="${msg}"/></span></td>
                                    <td><c:out value="${ticket.createdAt}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty ticket.estimatedMinHours and not empty ticket.estimatedMaxHours}">
                                                <fmt:formatNumber value="${ticket.estimatedMinHours}" maxFractionDigits="1"/>–<fmt:formatNumber value="${ticket.estimatedMaxHours}" maxFractionDigits="1"/> <fmt:message key="estimate.workingHours" bundle="${msg}"/>
                                            </c:when>
                                            <c:otherwise><fmt:message key="customer.noEstimate" bundle="${msg}"/></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:if test="${not empty ticket.expectedResolutionAt}"><c:out value="${ticket.expectedResolutionAt}"/></c:if>
                                        <c:if test="${ticket.overdue}"><span class="status-pill status-overdue"><fmt:message key="customer.overdue" bundle="${msg}"/></span></c:if>
                                    </td>
                                    <td><c:if test="${not empty ticket.resolvedAt}"><c:out value="${ticket.resolvedAt}"/></c:if></td>
                                    <td><a class="btn btn-secondary small-btn" href="${pageContext.request.contextPath}/employee/my-tickets?ticketId=${ticket.id}"><fmt:message key="common.view" bundle="${msg}"/></a></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table></div>
                </c:when>
                <c:otherwise>
                    <p class="empty-state"><fmt:message key="customer.emptyTickets" bundle="${msg}"/></p>
                </c:otherwise>
            </c:choose>
        </section>
        <c:if test="${param.ticketCreated eq 'true'}"><div class="alert alert-success"><fmt:message key="customer.ticketCreated" bundle="${msg}"/></div></c:if>
        <c:if test="${param.feedbackSubmitted eq 'true'}"><div class="alert alert-success"><fmt:message key="employee.feedbackSubmitted" bundle="${msg}"/></div></c:if>
        <c:if test="${not empty ticketDetails}">
            <section class="panel-card">
                <div class="panel-header"><h2><fmt:message key="common.ticketId" bundle="${msg}"/> #<c:out value="${ticketDetails.id}"/> — <c:out value="${ticketDetails.subject}"/></h2></div>
                <div class="profile-details">
                    <p><strong><fmt:message key="common.employee" bundle="${msg}"/>:</strong> <c:out value="${sessionScope.userName}"/> (#<c:out value="${ticketDetails.customerId}"/>)</p>
                    <p><strong><fmt:message key="common.category" bundle="${msg}"/>:</strong> <fmt:message key="category.${ticketDetails.category}" bundle="${msg}"/></p>
                    <p><strong><fmt:message key="customer.location" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.location}"/></p>
                    <c:if test="${not empty ticketDetails.otherCategoryDescription}"><p><strong><fmt:message key="customer.otherIssueDescription" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.otherCategoryDescription}"/></p></c:if>
                    <p><strong><fmt:message key="common.priority" bundle="${msg}"/>:</strong> <fmt:message key="ticket.${fn:toLowerCase(ticketDetails.priority)}" bundle="${msg}"/></p>
                    <p><strong><fmt:message key="common.status" bundle="${msg}"/>:</strong> <fmt:message key="ticket.${fn:toLowerCase(ticketDetails.status)}" bundle="${msg}"/></p>
                    <p><strong><fmt:message key="common.description" bundle="${msg}"/>:</strong><br><c:out value="${ticketDetails.description}"/></p>
                    <p><strong><fmt:message key="customer.estimatedTime" bundle="${msg}"/>:</strong>
                        <c:choose><c:when test="${not empty ticketDetails.estimatedMinHours and not empty ticketDetails.estimatedMaxHours}">
                            <fmt:formatNumber value="${ticketDetails.estimatedMinHours}" maxFractionDigits="1"/>–<fmt:formatNumber value="${ticketDetails.estimatedMaxHours}" maxFractionDigits="1"/> <fmt:message key="estimate.workingHours" bundle="${msg}"/>
                        </c:when><c:otherwise><fmt:message key="customer.noEstimate" bundle="${msg}"/></c:otherwise></c:choose>
                    </p>
                    <p><strong><fmt:message key="customer.expectedResolution" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.expectedResolutionAt}"/></p>
                    <p><strong><fmt:message key="customer.actualResolution" bundle="${msg}"/>:</strong> <c:out value="${ticketDetails.resolvedAt}"/></p>
                </div>
                <h3><fmt:message key="engineer.activity" bundle="${msg}"/></h3>
                <c:choose><c:when test="${not empty ticketComments}"><ul class="activity-list">
                    <c:forEach var="comment" items="${ticketComments}"><li><strong><fmt:message key="common.engineer" bundle="${msg}"/></strong> — <c:out value="${comment.createdAt}"/><p><c:out value="${comment.comment}"/></p></li></c:forEach>
                </ul></c:when><c:otherwise><p class="empty-state"><fmt:message key="common.noComments" bundle="${msg}"/></p></c:otherwise></c:choose>
                <c:if test="${ticketDetails.status eq 'RESOLVED' or ticketDetails.status eq 'CLOSED'}">
                    <c:choose><c:when test="${empty ticketFeedback}">
                        <form method="post" action="${pageContext.request.contextPath}/employee/feedback" class="ticket-form">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                            <input type="hidden" name="ticketId" value="${fn:escapeXml(ticketDetails.id)}">
                            <label for="feedback-rating"><fmt:message key="feedback.rating" bundle="${msg}"/></label>
                            <select id="feedback-rating" name="rating" required><option value="5">5</option><option value="4">4</option><option value="3">3</option><option value="2">2</option><option value="1">1</option></select>
                            <label for="feedback-comments"><fmt:message key="feedback.comments" bundle="${msg}"/></label>
                            <textarea id="feedback-comments" name="comments" maxlength="2000" rows="3"></textarea>
                            <button class="btn btn-primary" type="submit"><fmt:message key="feedback.submit" bundle="${msg}"/></button>
                        </form>
                    </c:when><c:otherwise><p><fmt:message key="feedback.alreadySubmitted" bundle="${msg}"/></p></c:otherwise></c:choose>
                </c:if>
            </section>
        </c:if>
    </main>

    <footer>
        <p><fmt:message key="common.footer" bundle="${msg}"/></p>
    </footer>
</body>
</html>
