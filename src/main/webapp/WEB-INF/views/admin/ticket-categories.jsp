<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.ticketCategories" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
    <div class="header-container">
        <div><div class="brand-title">TechNova Solutions Pvt. Ltd.</div><div class="brand-subtitle"><fmt:message key="admin.configureCategories" bundle="${msg}"/></div></div>
        <nav class="top-nav">
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/tickets"><fmt:message key="nav.tickets" bundle="${msg}"/></a>
            <a class="nav-link" href="${pageContext.request.contextPath}/admin/users"><fmt:message key="nav.users" bundle="${msg}"/></a>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a>
        </nav>
        <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
    </div>
</header>
<main class="dashboard-shell">
    <c:if test="${param.updated eq 'true'}"><div class="alert alert-success"><fmt:message key="admin.categorySettingsSaved" bundle="${msg}"/></div></c:if>
    <section class="panel-card">
        <div class="panel-header"><h1><fmt:message key="admin.configureCategories" bundle="${msg}"/></h1></div>
        <p class="muted-note"><fmt:message key="admin.estimateWorkHoursNote" bundle="${msg}"/></p>
        <div class="table-scroll">
            <table class="data-table">
                <thead><tr><th><fmt:message key="common.category" bundle="${msg}"/></th><th><fmt:message key="estimate.minimumHours" bundle="${msg}"/></th><th><fmt:message key="estimate.maximumHours" bundle="${msg}"/></th><th><fmt:message key="estimate.assessmentRequired" bundle="${msg}"/></th><th><fmt:message key="common.status" bundle="${msg}"/></th><th><fmt:message key="common.actions" bundle="${msg}"/></th></tr></thead>
                <tbody>
                <c:forEach var="category" items="${ticketCategories}">
                    <tr>
                        <td><fmt:message key="category.${category.code}" bundle="${msg}"/></td>
                        <td><input form="category-form-${fn:escapeXml(category.code)}" type="number" step="0.5" min="0.5" name="minHours" value="${category.estimateMinHours}" ${category.assessmentRequired ? 'disabled' : ''}></td>
                        <td><input form="category-form-${fn:escapeXml(category.code)}" type="number" step="0.5" min="0.5" name="maxHours" value="${category.estimateMaxHours}" ${category.assessmentRequired ? 'disabled' : ''}></td>
                        <td><input form="category-form-${fn:escapeXml(category.code)}" type="checkbox" name="assessmentRequired" value="true" ${category.assessmentRequired ? 'checked' : ''}></td>
                        <td><input form="category-form-${fn:escapeXml(category.code)}" type="checkbox" name="active" value="true" ${category.active ? 'checked' : ''}></td>
                        <td>
                            <form id="category-form-${fn:escapeXml(category.code)}" method="post" action="${pageContext.request.contextPath}/admin/ticket-categories">
                                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                                <input type="hidden" name="action" value="category">
                                <input type="hidden" name="categoryCode" value="${fn:escapeXml(category.code)}">
                                <button class="btn btn-primary small-btn" type="submit"><fmt:message key="common.save" bundle="${msg}"/></button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
    <section class="panel-card">
        <div class="panel-header"><h2><fmt:message key="estimate.priorityFactors" bundle="${msg}"/></h2></div>
        <div class="stats-grid">
            <c:forEach var="entry" items="${priorityFactors}">
                <form method="post" action="${pageContext.request.contextPath}/admin/ticket-categories" class="metric-card">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                    <input type="hidden" name="action" value="priority">
                    <input type="hidden" name="priority" value="${entry.key}">
                    <label for="factor-${fn:toLowerCase(entry.key)}"><fmt:message key="ticket.${fn:toLowerCase(entry.key)}" bundle="${msg}"/> <fmt:message key="estimate.priorityMultiplier" bundle="${msg}"/></label>
                    <input id="factor-${fn:toLowerCase(entry.key)}" type="number" name="factor" min="0.1" max="5" step="0.05" value="${entry.value}" required>
                    <button class="btn btn-secondary small-btn" type="submit"><fmt:message key="common.save" bundle="${msg}"/></button>
                </form>
            </c:forEach>
        </div>
    </section>
</main>
<footer><p><fmt:message key="common.footer" bundle="${msg}"/></p></footer>
</body>
</html>
