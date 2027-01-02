package com.igor.jwt_guard.api.integration;

import com.igor.jwt_guard.TestcontainersConfiguration;
import com.igor.jwt_guard.api.dto.auth.request.LoginRequestDTO;
import com.igor.jwt_guard.api.dto.auth.request.UserRegisterRequestDTO;
import com.igor.jwt_guard.infrastructure.persistence.repositories.RefreshTokenRepository;
import com.igor.jwt_guard.infrastructure.persistence.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public class LoginIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void cleanDatabase() throws Exception {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();

        UserRegisterRequestDTO user = new UserRegisterRequestDTO(
                "Igor", "igor@gmail.com", "Strong123@"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)));
    }

    @Test
    @DisplayName("Should Return Tokens When Credentials Are Valid")
    void shouldReturnTokensWhenCredentialsAreValid() throws Exception {
        LoginRequestDTO request = new LoginRequestDTO("igor@gmail.com", "Strong123@");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }


    @ParameterizedTest
    @CsvSource({
            "igor@gmail.com, Wrong123@",
            "outro@gmail.com, Strong123@"})
    @DisplayName("Should Return Unauthorized When Credentials Are Invalid")
    void shouldUnauthorizedWhenCredentialsAreInvalid(String email, String password) throws Exception {
        LoginRequestDTO request = new LoginRequestDTO(email, password);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
