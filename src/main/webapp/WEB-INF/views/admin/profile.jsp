<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title><fmt:message key="page.adminProfile" bundle="${msg}"/> | HelpDesk</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
<header><div class="header-container"><div><div class="brand-title">TechNova Solutions Pvt. Ltd.</div><div class="brand-subtitle"><fmt:message key="profile.title" bundle="${msg}"/></div></div><nav class="top-nav"><a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/users"><fmt:message key="nav.users" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/tickets"><fmt:message key="nav.tickets" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/reports"><fmt:message key="nav.reports" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/notifications"><fmt:message key="nav.notifications" bundle="${msg}"/></a><a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/ticket-categories"><fmt:message key="admin.configureCategories" bundle="${msg}"/></a></nav><%@ include file="/WEB-INF/views/common/language-selector.jspf" %></div></header>
<main class="admin-shell"><section class="panel-card"><div class="panel-header"><h1><fmt:message key="profile.title" bundle="${msg}"/></h1></div>
    <c:if test="${not empty successMessage}"><div class="alert alert-success"><%@ include file="/WEB-INF/views/common/alert-message.jspf" %></div></c:if>
    <c:if test="${not empty errorMessage}"><div class="alert alert-error"><%@ include file="/WEB-INF/views/common/alert-message.jspf" %></div></c:if>
    <p><strong><fmt:message key="profile.email" bundle="${msg}"/>:</strong> <c:out value="${profile.email}"/></p><p><strong><fmt:message key="profile.role" bundle="${msg}"/>:</strong> <c:out value="${profile.role}"/></p>
    <form method="post" action="${pageContext.request.contextPath}/admin/profile" class="ticket-form">
        <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
        <div class="form-group"><label for="profile-name"><fmt:message key="profile.name" bundle="${msg}"/></label><input id="profile-name" name="name" maxlength="100" required value="${fn:escapeXml(profile.name)}"></div>
        <div class="form-group"><label for="profile-phone"><fmt:message key="common.phone" bundle="${msg}"/></label><input id="profile-phone" name="phone" maxlength="20" value="${fn:escapeXml(profile.phone)}"></div>
        <p><fmt:message key="profile.notEditable" bundle="${msg}"/></p>
        <button type="submit" class="btn btn-primary"><fmt:message key="common.save" bundle="${msg}"/></button>
    </form>
</section></main><footer><p><fmt:message key="common.footer" bundle="${msg}"/></p></footer></body></html>
