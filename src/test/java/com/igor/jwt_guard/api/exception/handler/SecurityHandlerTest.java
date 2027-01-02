package com.igor.jwt_guard.api.exception.handler;

import com.igor.jwt_guard.api.exception.custom.ForbiddenException;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.security.config.SecurityConfig;
import com.igor.jwt_guard.infrastructure.security.filters.JwtSecurityFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SecurityHandlerTest.FakeController.class)
@Import({SecurityConfig.class, SecurityHandler.class, SecurityHandlerTest.FakeController.class})
class SecurityHandlerTest {

    @RestController
    static class FakeController {

        @GetMapping("/test/admin")
        @PreAuthorize("hasRole('ADMIN')")
        String admin() {
            return "ok";
        }

        @GetMapping("/test/custom-unauthorized")
        String customUnauthorized() {
            throw new UnauthorizedException("Invalid or expired token");
        }

        @GetMapping("/test/custom-forbidden")
        @PreAuthorize("isAuthenticated()")
        String customForbidden() {
            throw new ForbiddenException("Account does not have required privileges");
        }
    }

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private JwtSecurityFilter jwtSecurityFilter;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        doAnswer(invocation -> {
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(jwtSecurityFilter).doFilter(any(), any(), any());

        this.mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @DisplayName("Should return 401 when request is not authenticated")
    void shouldReturn401WhenRequestIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/test/admin"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication required"))
                .andExpect(jsonPath("$.pathURI").value("/test/admin"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    @DisplayName("Should return 401 when Authorization header has an invalid token")
    void shouldReturn401WhenTokenIsInvalid() throws Exception {
        mockMvc.perform(get("/test/admin")
                        .header("Authorization", "Bearer INVALID-TOKEN"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Authentication required"))
                .andExpect(jsonPath("$.pathURI").value("/test/admin"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    @DisplayName("Should return 401 with custom message when UnauthorizedException is thrown")
    @WithMockUser(roles = "USER")
    void shouldReturn401WithCustomMessageWhenUnauthorizedExceptionOccurs() throws Exception {
        mockMvc.perform(get("/test/custom-unauthorized"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid or expired token"))
                .andExpect(jsonPath("$.pathURI").value("/test/custom-unauthorized"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    @DisplayName("Should return 403 when user accesses admin endpoint")
    @WithMockUser(roles = "USER")
    void shouldReturn403WhenUserAccessesAdminEndpoint() throws Exception {
        mockMvc.perform(get("/test/admin"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("You do not have permission to access this resource"))
                .andExpect(jsonPath("$.pathURI").value("/test/admin"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    @DisplayName("Should return 403 with custom message when ForbiddenException is thrown")
    @WithMockUser(roles = "USER")
    void shouldReturn403WithCustomMessageWhenForbiddenExceptionOccurs() throws Exception {
        mockMvc.perform(get("/test/custom-forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("Account does not have required privileges"))
                .andExpect(jsonPath("$.pathURI").value("/test/custom-forbidden"))
                .andExpect(jsonPath("$.details").isEmpty());
    }
}