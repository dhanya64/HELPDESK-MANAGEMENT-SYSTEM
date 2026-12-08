<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.manageUsers" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header><div class="header-container"><div><div class="brand-title">TechNova Solutions Pvt. Ltd.</div><div class="brand-subtitle"><fmt:message key="nav.users" bundle="${msg}"/></div></div>
    <nav class="top-nav"><a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/users"><fmt:message key="nav.users" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/tickets"><fmt:message key="nav.tickets" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/assign-tickets"><fmt:message key="nav.assignments" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/reports"><fmt:message key="nav.reports" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/notifications"><fmt:message key="nav.notifications" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/profile"><fmt:message key="nav.profile" bundle="${msg}"/></a><a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a><a class="nav-link" href="${pageContext.request.contextPath}/admin/ticket-categories"><fmt:message key="admin.configureCategories" bundle="${msg}"/></a></nav><%@ include file="/WEB-INF/views/common/language-selector.jspf" %></div></header>
<main class="admin-shell">
    <c:if test="${not empty errorMessage}"><div class="alert alert-error"><%@ include file="/WEB-INF/views/common/alert-message.jspf" %></div></c:if>
    <c:if test="${param.updated eq 'true'}"><div class="alert alert-success"><fmt:message key="users.saved" bundle="${msg}"/></div></c:if>
    <section class="panel-card">
        <div class="panel-header"><h1><fmt:message key="users.title" bundle="${msg}"/></h1></div>
        <form method="get" action="${pageContext.request.contextPath}/admin/users" class="filter-form">
            <fmt:message key="users.searchPlaceholder" bundle="${msg}" var="userSearchPlaceholder"/>
            <label><fmt:message key="common.search" bundle="${msg}"/> <input name="search" value="${fn:escapeXml(searchTerm)}" maxlength="150" placeholder="${userSearchPlaceholder}"></label>
            <label><fmt:message key="common.role" bundle="${msg}"/> <select name="role"><option value=""><fmt:message key="common.all" bundle="${msg}"/></option><option value="EMPLOYEE" ${roleFilter eq 'EMPLOYEE' ? 'selected' : ''}><fmt:message key="common.customer" bundle="${msg}"/></option><option value="ENGINEER" ${roleFilter eq 'ENGINEER' ? 'selected' : ''}><fmt:message key="admin.engineers" bundle="${msg}"/></option></select></label>
            <label><fmt:message key="common.accountStatus" bundle="${msg}"/> <select name="status"><option value=""><fmt:message key="common.all" bundle="${msg}"/></option><option value="ACTIVE" ${statusFilter eq 'ACTIVE' ? 'selected' : ''}><fmt:message key="common.active" bundle="${msg}"/></option><option value="INACTIVE" ${statusFilter eq 'INACTIVE' ? 'selected' : ''}><fmt:message key="common.deactivated" bundle="${msg}"/></option></select></label>
            <button type="submit" class="btn btn-primary"><fmt:message key="common.search" bundle="${msg}"/></button>
        </form>
        <c:choose><c:when test="${not empty users}">
            <div class="table-scroll"><table class="data-table"><thead><tr><th><fmt:message key="common.id" bundle="${msg}"/></th><th><fmt:message key="common.name" bundle="${msg}"/></th><th><fmt:message key="common.email" bundle="${msg}"/></th><th><fmt:message key="common.role" bundle="${msg}"/></th><th><fmt:message key="common.department" bundle="${msg}"/></th><th><fmt:message key="common.status" bundle="${msg}"/></th><th><fmt:message key="common.created" bundle="${msg}"/></th><th><fmt:message key="common.actions" bundle="${msg}"/></th></tr></thead><tbody>
                <c:forEach var="user" items="${users}"><tr>
                    <td><c:out value="${user.id}"/></td><td><c:out value="${user.name}"/></td><td><c:out value="${user.email}"/></td>
                    <td><fmt:message key="role.${fn:toLowerCase(user.role)}" bundle="${msg}"/></td><td><c:out value="${user.departmentName}"/></td>
                    <td><fmt:message key="${user.active ? 'common.active' : 'common.deactivated'}" bundle="${msg}"/></td><td><c:out value="${user.createdAt}"/></td>
                    <td><a class="btn btn-secondary small-btn" href="${pageContext.request.contextPath}/admin/users?userId=${user.id}"><fmt:message key="users.detailsEdit" bundle="${msg}"/></a>
                        <form method="post" action="${pageContext.request.contextPath}/admin/users" class="inline-form">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}"><input type="hidden" name="action" value="toggle-active">
                            <input type="hidden" name="userId" value="${fn:escapeXml(user.id)}"><input type="hidden" name="active" value="${user.active ? 'false' : 'true'}">
                            <button type="submit" class="btn btn-secondary small-btn"><fmt:message key="${user.active ? 'users.deactivate' : 'users.activate'}" bundle="${msg}"/></button>
                        </form>
                    </td>
                </tr></c:forEach>
            </tbody></table></div>
        </c:when><c:otherwise><p class="empty-state"><fmt:message key="users.noMatch" bundle="${msg}"/></p></c:otherwise></c:choose>
    </section>

    <c:if test="${not empty selectedUser}">
        <section class="panel-card">
            <div class="panel-header"><h2><fmt:message key="users.edit" bundle="${msg}"/>: <c:out value="${selectedUser.name}"/></h2></div>
            <form method="post" action="${pageContext.request.contextPath}/admin/users" class="ticket-form">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}"><input type="hidden" name="action" value="update-user"><input type="hidden" name="userId" value="${fn:escapeXml(selectedUser.id)}">
                <div class="form-group"><label for="edit-name"><fmt:message key="common.name" bundle="${msg}"/></label><input id="edit-name" name="name" maxlength="100" required value="${fn:escapeXml(selectedUser.name)}"></div>
                <div class="form-group"><label for="edit-email"><fmt:message key="common.email" bundle="${msg}"/></label><input id="edit-email" name="email" type="email" maxlength="150" required value="${fn:escapeXml(selectedUser.email)}"></div>
                <div class="form-group"><label for="edit-phone"><fmt:message key="common.phone" bundle="${msg}"/></label><input id="edit-phone" name="phone" maxlength="20" value="${fn:escapeXml(selectedUser.phone)}"></div>
                <div class="form-group"><label for="edit-department"><fmt:message key="common.department" bundle="${msg}"/></label><select id="edit-department" name="departmentId"><option value=""><fmt:message key="common.none" bundle="${msg}"/></option><c:forEach var="department" items="${departments}"><option value="${department.id}" ${selectedUser.departmentId eq department.id ? 'selected' : ''}><c:out value="${department.name}"/></option></c:forEach></select></div>
                <p><fmt:message key="users.rolePasswordNote" bundle="${msg}"/></p><button class="btn btn-primary" type="submit"><fmt:message key="users.saveDetails" bundle="${msg}"/></button>
            </form>
        </section>
    </c:if>

    <section class="panel-card">
        <div class="panel-header"><h2><fmt:message key="users.createEngineer" bundle="${msg}"/></h2></div>
        <form method="post" action="${pageContext.request.contextPath}/admin/users" class="ticket-form">
            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}"><input type="hidden" name="action" value="create-engineer">
            <div class="form-group"><label for="new-name"><fmt:message key="common.name" bundle="${msg}"/></label><input id="new-name" name="name" maxlength="100" required></div>
            <div class="form-group"><label for="new-email"><fmt:message key="common.email" bundle="${msg}"/></label><input id="new-email" name="email" type="email" maxlength="150" required></div>
            <div class="form-group"><label for="new-password"><fmt:message key="common.temporaryPassword" bundle="${msg}"/></label><input id="new-password" name="password" type="password" minlength="10" maxlength="128" required autocomplete="new-password"></div>
            <div class="form-group"><label for="new-phone"><fmt:message key="common.phone" bundle="${msg}"/></label><input id="new-phone" name="phone" maxlength="20"></div>
            <div class="form-group"><label for="new-department"><fmt:message key="common.department" bundle="${msg}"/></label><select id="new-department" name="departmentId"><option value=""><fmt:message key="common.none" bundle="${msg}"/></option><c:forEach var="department" items="${departments}"><option value="${department.id}"><c:out value="${department.name}"/></option></c:forEach></select></div>
            <p><fmt:message key="users.engineerRestriction" bundle="${msg}"/></p>
            <button class="btn btn-primary" type="submit"><fmt:message key="users.createEngineerButton" bundle="${msg}"/></button>
        </form>
    </section>
</main>
<footer><p><fmt:message key="common.footer" bundle="${msg}"/></p></footer>
</body>
</html>
