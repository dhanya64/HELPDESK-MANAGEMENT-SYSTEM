package com.technova.helpdesk.servlet;

import com.technova.helpdesk.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LanguageServletTest {

    @ParameterizedTest
    @ValueSource(strings = {"EMPLOYEE", "ENGINEER", "ADMIN"})
    void savesTamilPreferenceForEachAuthenticatedRoleAndReturnsToCurrentPage(String role) throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("language")).thenReturn("ta");
        when(request.getParameter("returnTo")).thenReturn("/helpdesk/" + role.toLowerCase() + "/dashboard?updated=true");
        when(request.getContextPath()).thenReturn("/helpdesk");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("userId")).thenReturn(42L);
        when(session.getAttribute("role")).thenReturn(role);
        when(userService.updatePreferredLanguage(42L, "ta")).thenReturn(true);

        new LanguageServlet(userService).doPost(request, response);

        verify(userService).updatePreferredLanguage(42L, "ta");
        verify(session).setAttribute("language", "ta");
        String rolePath = role.equals("EMPLOYEE") ? "employee" : role.toLowerCase();
        verify(response).sendRedirect("/helpdesk/" + rolePath + "/dashboard?updated=true");
    }

    @ParameterizedTest
    @ValueSource(strings = {"EMPLOYEE", "ENGINEER", "ADMIN"})
    void savesEnglishPreferenceForEachAuthenticatedRole(String role) throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("language")).thenReturn("en");
        String route = role.equals("ADMIN") ? "admin/dashboard" : role.toLowerCase() + "/profile";
        when(request.getParameter("returnTo")).thenReturn("/helpdesk/" + route);
        when(request.getContextPath()).thenReturn("/helpdesk");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("userId")).thenReturn(42L);
        when(session.getAttribute("role")).thenReturn(role);
        when(userService.updatePreferredLanguage(42L, "en")).thenReturn(true);

        new LanguageServlet(userService).doPost(request, response);

        verify(userService).updatePreferredLanguage(42L, "en");
        verify(session).setAttribute("language", "en");
        verify(response).sendRedirect("/helpdesk/" + route);
    }

    @Test
    void rejectsUnsupportedLanguageWithoutPersistingIt() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("language")).thenReturn("fr");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("userId")).thenReturn(42L);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");

        new LanguageServlet(userService).doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported language selection.");
        verify(userService, never()).updatePreferredLanguage(42L, "fr");
        verify(session, never()).setAttribute("language", "fr");
    }

    @Test
    void rejectsRequestsWithoutValidCsrfToken() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("invalid-token");
        when(session.getAttribute("csrfToken")).thenReturn("expected-token");

        new LanguageServlet(userService).doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
        verify(userService, never()).updatePreferredLanguage(42L, "en");
    }

    @Test
    void rejectsRequestsWithMissingCsrfToken() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn(null);

        new LanguageServlet(userService).doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
        verify(userService, never()).updatePreferredLanguage(42L, "en");
        verify(session, never()).setAttribute("language", "ta");
    }

    @Test
    void allowsAnonymousSessionLanguageChoiceWithoutWritingUserPreference() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("language")).thenReturn("ta");
        when(request.getParameter("returnTo")).thenReturn("/helpdesk/login");
        when(request.getContextPath()).thenReturn("/helpdesk");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("userId")).thenReturn(null);

        new LanguageServlet(userService).doPost(request, response);

        verify(session).setAttribute("language", "ta");
        verify(userService, never()).updatePreferredLanguage(42L, "ta");
        verify(response).sendRedirect("/helpdesk/login");
    }

    @Test
    void redirectsToContextRootWhenPreviousPageIsMissingOrOutsideApplication() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("language")).thenReturn("ta");
        when(request.getParameter("returnTo")).thenReturn("/another-app/page");
        when(request.getContextPath()).thenReturn("/helpdesk");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("userId")).thenReturn(null);

        new LanguageServlet(userService).doPost(request, response);

        verify(session).setAttribute("language", "ta");
        verify(response).sendRedirect("/helpdesk/");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://attacker.example/",
            "/helpdesk/WEB-INF/views/admin/dashboard.jsp",
            "/helpdesk/admin/../login",
            "/helpdesk//attacker.example/"
    })
    void doesNotRedirectToExternalOrPrivateJspUrls(String returnTo) throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("language")).thenReturn("ta");
        when(request.getParameter("returnTo")).thenReturn(returnTo);
        when(request.getContextPath()).thenReturn("/helpdesk");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("userId")).thenReturn(42L);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        UserService userService = mock(UserService.class);
        when(userService.updatePreferredLanguage(42L, "ta")).thenReturn(true);

        new LanguageServlet(userService).doPost(request, response);

        verify(session).setAttribute("language", "ta");
        verify(response).sendRedirect("/helpdesk/");
        verify(response, never()).sendRedirect(org.mockito.ArgumentMatchers.contains("/WEB-INF"));
    }

    @Test
    void redirectsCorrectlyWhenApplicationIsDeployedAtServerRoot() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        UserService userService = mock(UserService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("language")).thenReturn("en");
        when(request.getParameter("returnTo")).thenReturn("/");
        when(request.getContextPath()).thenReturn("");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("userId")).thenReturn(null);

        new LanguageServlet(userService).doPost(request, response);

        verify(session).setAttribute("language", "en");
        verify(response).sendRedirect("/");
    }
}
