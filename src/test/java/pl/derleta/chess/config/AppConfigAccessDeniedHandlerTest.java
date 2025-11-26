package pl.derleta.chess.config;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.MissingCsrfTokenException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.access.ExceptionTranslationFilter;

import java.io.IOException;
import java.lang.reflect.Field;

@SpringBootTest
@ActiveProfiles("test")
class AppConfigAccessDeniedHandlerTest {

    @Autowired
    private SecurityFilterChain securityFilterChain;

    private AccessDeniedHandler extractHandler() throws NoSuchFieldException, IllegalAccessException {
        for (var filter : securityFilterChain.getFilters()) {
            if (filter instanceof ExceptionTranslationFilter etf) {
                Field f = ExceptionTranslationFilter.class.getDeclaredField("accessDeniedHandler");
                f.setAccessible(true);
                return (AccessDeniedHandler) f.get(etf);
            }
        }
        throw new IllegalStateException("AccessDeniedHandler not found");
    }

    @Test
    void accessDeniedHandler_missingCsrfToken_writesSpecificMessage() throws Exception {
        // Arrange
        AccessDeniedHandler handler = extractHandler();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MissingCsrfTokenException ex = new MissingCsrfTokenException("CSRF token missing");

        // Act
        handler.handle(request, response, ex);

        // Assert
        Assertions.assertEquals(403, response.getStatus());
        Assertions.assertEquals("CSRF token is missing or invalid.", response.getContentAsString());
    }

    @Test
    void accessDeniedHandler_genericAccessDenied_writesMessageWithException() throws IOException, ServletException, NoSuchFieldException, IllegalAccessException {
        // Arrange
        AccessDeniedHandler handler = extractHandler();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        AccessDeniedException ex = new AccessDeniedException("Not allowed");

        // Act
        handler.handle(request, response, ex);

        // Assert
        Assertions.assertEquals(403, response.getStatus());
        Assertions.assertEquals("Access Denied: Not allowed", response.getContentAsString());
    }
}
