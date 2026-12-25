package com.igor.jwt_guard.exception.handler;

import com.igor.jwt_guard.infrastructure.config.SecurityConfig;
import com.igor.jwt_guard.infrastructure.filter.JwtSecurityFilter;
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
import org.springframework.test.web.servlet.ResultActions;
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
        ResultActions result = mockMvc.perform(get("/test/admin"))
                .andExpect(status().isUnauthorized());

        assertError(result, 401, "Unauthorized", "Authentication required");
    }

    @Test
    @DisplayName("Should return 401 when Authorization header has an invalid token")
    void shouldReturn401WhenTokenIsInvalid() throws Exception {
        ResultActions result = mockMvc.perform(get("/test/admin")
                        .header("Authorization", "Bearer INVALID-TOKEN"))
                .andExpect(status().isUnauthorized());

        assertError(result, 401, "Unauthorized", "Authentication required");
    }

    @Test
    @DisplayName("Should return 403 when user accesses admin endpoint")
    @WithMockUser(roles = "USER")
    void shouldReturn403WhenUserAccessesAdminEndpoint() throws Exception {
        ResultActions result = mockMvc.perform(get("/test/admin"))
                .andExpect(status().isForbidden());

        assertError(result, 403, "Forbidden",
                "You do not have permission to access this resource");
    }

    private void assertError(ResultActions result, int status, String error, String message)
            throws Exception {
        result.andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.error").value(error))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.pathURI").value("/test/admin"))
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @RestController
    static class FakeController {

        @GetMapping("/test/admin")
        @PreAuthorize("hasRole('ADMIN')")
        String admin() {
            return "ok";
        }
    }
}