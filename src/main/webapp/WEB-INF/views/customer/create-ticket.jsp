<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.createTicket" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="customer.createTicket" bundle="${msg}"/></div>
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
        <div class="panel-card wide-panel">
            <div class="panel-header">
                <h2><fmt:message key="customer.createNewTicket" bundle="${msg}"/></h2>
                <a href="${pageContext.request.contextPath}/employee/dashboard" class="btn btn-secondary small-btn"><fmt:message key="common.backDashboard" bundle="${msg}"/></a>
            </div>

            <c:if test="${not empty estimate}">
                <div class="alert alert-info" role="status">
                    <strong><fmt:message key="customer.estimatePreview" bundle="${msg}"/>:</strong>
                    <c:choose>
                        <c:when test="${estimate.assessmentRequired}">
                            <fmt:message key="customer.noEstimate" bundle="${msg}"/>
                        </c:when>
                        <c:otherwise>
                            <c:choose>
                                <c:when test="${estimate.minHours mod 8 eq 0 and estimate.maxHours mod 8 eq 0}">
                                    <fmt:formatNumber value="${estimate.minHours / 8}" maxFractionDigits="1"/>–<fmt:formatNumber value="${estimate.maxHours / 8}" maxFractionDigits="1"/>
                                    <fmt:message key="estimate.workingDays" bundle="${msg}"/>
                                </c:when>
                                <c:otherwise>
                                    <fmt:formatNumber value="${estimate.minHours}" maxFractionDigits="1"/>–<fmt:formatNumber value="${estimate.maxHours}" maxFractionDigits="1"/>
                                    <fmt:message key="estimate.workingHours" bundle="${msg}"/>
                                </c:otherwise>
                            </c:choose>
                            <br><strong><fmt:message key="customer.expectedResolution" bundle="${msg}"/>:</strong>
                            <c:out value="${estimate.expectedResolutionAt}"/>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error"><%@ include file="/WEB-INF/views/common/alert-message.jspf" %></div>
            </c:if>

            <form method="post" action="${pageContext.request.contextPath}/employee/create-ticket" class="ticket-form">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                <div class="form-grid two-col">
                    <div class="form-group">
                        <label><fmt:message key="common.employee" bundle="${msg}"/></label>
                        <input class="form-control" value="${fn:escapeXml(sessionScope.userName)}" readonly>
                    </div>
                    <div class="form-group">
                        <label><fmt:message key="common.employeeId" bundle="${msg}"/></label>
                        <input class="form-control" value="${fn:escapeXml(sessionScope.userId)}" readonly>
                    </div>
                </div>
                <div class="form-group">
                    <label for="subject"><fmt:message key="common.subject" bundle="${msg}"/></label>
                    <input id="subject" name="subject" type="text" class="form-control" maxlength="255" value="${fn:escapeXml(enteredSubject)}" required>
                </div>

                <div class="form-grid two-col">
                    <div class="form-group">
                        <label for="category"><fmt:message key="common.category" bundle="${msg}"/></label>
                        <select id="category" name="category" class="form-control" required>
                            <c:forEach var="category" items="${ticketCategories}">
                                <option value="${fn:escapeXml(category.code)}" ${enteredCategory eq category.code ? 'selected' : ''}>
                                    <fmt:message key="category.${category.code}" bundle="${msg}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="priority"><fmt:message key="common.priority" bundle="${msg}"/></label>
                        <select id="priority" name="priority" class="form-control">
                            <option value="LOW" ${enteredPriority eq 'LOW' ? 'selected' : ''}><fmt:message key="ticket.low" bundle="${msg}"/></option>
                            <option value="MEDIUM" ${empty enteredPriority or enteredPriority eq 'MEDIUM' ? 'selected' : ''}><fmt:message key="ticket.medium" bundle="${msg}"/></option>
                            <option value="HIGH" ${enteredPriority eq 'HIGH' ? 'selected' : ''}><fmt:message key="ticket.high" bundle="${msg}"/></option>
                            <option value="CRITICAL" ${enteredPriority eq 'CRITICAL' ? 'selected' : ''}><fmt:message key="ticket.critical" bundle="${msg}"/></option>
                        </select>
                    </div>
                </div>

                <div class="form-grid two-col">
                    <div class="form-group">
                        <label for="location"><fmt:message key="customer.location" bundle="${msg}"/></label>
                        <input id="location" name="location" type="text" maxlength="120" class="form-control" value="${fn:escapeXml(enteredLocation)}" required>
                    </div>
                    <div class="form-group">
                        <label for="otherCategoryDescription"><fmt:message key="customer.otherIssueDescription" bundle="${msg}"/></label>
                        <input id="otherCategoryDescription" name="otherCategoryDescription" type="text" maxlength="500" class="form-control" value="${fn:escapeXml(enteredOtherDescription)}">
                        <small class="muted-note"><fmt:message key="customer.otherIssueHint" bundle="${msg}"/></small>
                    </div>
                </div>

                <div class="form-group">
                    <label for="description"><fmt:message key="customer.issueDescription" bundle="${msg}"/></label>
                    <textarea id="description" name="description" class="form-control" rows="8" required><c:out value="${enteredDescription}"/></textarea>
                </div>

                <div class="form-actions">
                    <button type="submit" class="btn btn-secondary" name="action" value="estimate"><fmt:message key="customer.checkEstimate" bundle="${msg}"/></button>
                    <button type="submit" class="btn btn-primary"><fmt:message key="customer.submitTicket" bundle="${msg}"/></button>
                    <a href="${pageContext.request.contextPath}/employee/dashboard" class="btn btn-secondary"><fmt:message key="common.cancel" bundle="${msg}"/></a>
                </div>
            </form>
        </div>
    </main>

    <footer>
        <p><fmt:message key="common.footer" bundle="${msg}"/></p>
    </footer>
</body>
</html>
