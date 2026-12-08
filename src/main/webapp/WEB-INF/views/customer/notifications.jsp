<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.notifications" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="notification.title" bundle="${msg}"/></div>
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
        <section class="panel-card">
            <div class="panel-header">
                <h2><fmt:message key="notification.title" bundle="${msg}"/></h2>
                <span class="status-pill status-open"><c:out value="${unreadCount}" /> <fmt:message key="notification.unread" bundle="${msg}"/></span>
            </div>

            <c:choose>
                <c:when test="${not empty notifications}">
                    <div class="notification-list">
                        <c:forEach var="notification" items="${notifications}">
                            <div class="notification-item ${notification.read ? 'notification-read' : 'notification-unread'}">
                                <div class="notification-header">
                                    <strong><c:out value="${notification.type}" /></strong>
                                    <span><c:out value="${notification.createdAt}" /></span>
                                </div>
                                <p><c:out value="${notification.message}" /></p>
                                <c:if test="${!notification.read}">
                                    <form method="post" action="${pageContext.request.contextPath}/employee/notifications">
                                        <input type="hidden" name="action" value="mark-read">
                                        <input type="hidden" name="notificationId" value="${notification.id}">
                                        <button type="submit" class="btn btn-secondary small-btn"><fmt:message key="common.markRead" bundle="${msg}"/></button>
                                    </form>
                                </c:if>
                            </div>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <p class="empty-state"><fmt:message key="notification.empty" bundle="${msg}"/></p>
                </c:otherwise>
            </c:choose>
        </section>
    </main>

    <footer>
        <p><fmt:message key="common.footer" bundle="${msg}"/></p>
    </footer>
</body>
</html>
