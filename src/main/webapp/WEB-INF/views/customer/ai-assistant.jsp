<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ include file="/WEB-INF/views/common/localization.jspf" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="${sessionScope.language eq 'ta' ? 'ta' : 'en'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><fmt:message key="page.aiAssistant" bundle="${msg}"/> | HelpDesk</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <header>
        <div class="header-container">
            <div>
                <div class="brand-title">TechNova Solutions Pvt. Ltd.</div>
                <div class="brand-subtitle"><fmt:message key="customer.portal" bundle="${msg}"/></div>
            </div>
            <fmt:message key="customer.portal" bundle="${msg}" var="employeeNavigationLabel"/>
            <nav class="top-nav" aria-label="${employeeNavigationLabel}">
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/dashboard"><fmt:message key="nav.dashboard" bundle="${msg}"/></a>
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/my-tickets"><fmt:message key="nav.myTickets" bundle="${msg}"/></a>
                <a class="nav-link" href="${pageContext.request.contextPath}/employee/ai-assistant" aria-current="page"><fmt:message key="nav.assistant" bundle="${msg}"/></a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/logout"><fmt:message key="nav.logout" bundle="${msg}"/></a>
            </nav>
            <%@ include file="/WEB-INF/views/common/language-selector.jspf" %>
        </div>
    </header>

    <main class="dashboard-shell">
        <section class="dashboard-welcome">
            <span class="company-badge"><fmt:message key="customer.portal" bundle="${msg}"/></span>
            <h1 class="welcome-title"><fmt:message key="customer.helpTitle" bundle="${msg}"/></h1>
            <p class="welcome-description"><fmt:message key="customer.aiIntro" bundle="${msg}"/></p>
        </section>

        <fmt:message key="assistant.chatLabel" bundle="${msg}" var="assistantChatLabel"/>
        <section class="assistant-card" aria-label="${assistantChatLabel}">
            <div class="assistant-heading">
                <div>
                    <h2><fmt:message key="customer.howCanHelp" bundle="${msg}"/></h2>
                    <p class="assistant-note"><fmt:message key="customer.faqOnly" bundle="${msg}"/></p>
                </div>
                <form method="post" action="${pageContext.request.contextPath}/employee/ai-assistant">
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                    <input type="hidden" name="action" value="clear">
                    <button type="submit" class="btn btn-secondary small-btn"><fmt:message key="common.clearChat" bundle="${msg}"/></button>
                </form>
            </div>

            <c:if test="${not empty errorMessage}">
                <div class="alert alert-error">
                    <c:choose>
                        <c:when test="${errorMessage eq 'Questions must be 500 characters or fewer.'}"><fmt:message key="assistant.error.long" bundle="${msg}"/></c:when>
                        <c:otherwise><fmt:message key="assistant.error.required" bundle="${msg}"/></c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <div class="assistant-messages" aria-live="polite">
                <div class="chat-message assistant-message">
                    <strong><fmt:message key="customer.helpTitle" bundle="${msg}"/></strong>
                    <p><fmt:message key="customer.assistantWelcome" bundle="${msg}"/></p>
                </div>
                <c:forEach var="message" items="${messages}">
                    <div class="chat-message ${message.sender eq 'You' ? 'customer-message' : 'assistant-message'}">
                        <strong><c:choose><c:when test="${message.sender eq 'You'}"><fmt:message key="customer.you" bundle="${msg}"/></c:when><c:otherwise><fmt:message key="customer.helpTitle" bundle="${msg}"/></c:otherwise></c:choose></strong>
                        <p><c:out value="${message.content}" /></p>
                    </div>
                </c:forEach>
            </div>

            <div class="suggested-questions">
                <h3><fmt:message key="customer.suggestedQuestions" bundle="${msg}"/></h3>
                <div class="suggestion-list">
                    <c:forEach var="suggestion" items="${suggestedQuestions}">
                        <form method="post" action="${pageContext.request.contextPath}/employee/ai-assistant">
                            <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                            <button type="submit" name="question" value="${fn:escapeXml(suggestion)}"
                                    class="btn btn-secondary small-btn">
                                <c:out value="${suggestion}" />
                            </button>
                        </form>
                    </c:forEach>
                </div>
            </div>

            <fmt:message key="customer.questionPlaceholder" bundle="${msg}" var="questionPlaceholder"/>
            <form method="post" action="${pageContext.request.contextPath}/employee/ai-assistant" class="assistant-input-form">
                <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">
                <label for="question"><fmt:message key="customer.yourQuestion" bundle="${msg}"/></label>
                <div class="assistant-input-row">
                    <input id="question" name="question" type="text" class="form-control" maxlength="500"
                           required placeholder="${questionPlaceholder}"
                           value="${fn:escapeXml(enteredQuestion)}">
                    <button type="submit" class="btn btn-primary"><fmt:message key="common.send" bundle="${msg}"/></button>
                </div>
            </form>
        </section>
    </main>

    <footer>
        <p><fmt:message key="common.footer" bundle="${msg}"/></p>
    </footer>
</body>
</html>
