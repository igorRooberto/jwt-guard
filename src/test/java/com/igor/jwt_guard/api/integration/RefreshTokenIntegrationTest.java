package com.igor.jwt_guard.api.integration;

import com.igor.jwt_guard.TestcontainersConfiguration;
import com.igor.jwt_guard.api.dto.auth.request.LoginRequestDTO;
import com.igor.jwt_guard.api.dto.auth.request.UserRegisterRequestDTO;
import com.igor.jwt_guard.api.dto.auth.request.RefreshTokenRequestDTO;
import com.igor.jwt_guard.infrastructure.persistence.repositories.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
public class RefreshTokenIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private String refreshToken;

    @BeforeEach
    void cleanDatabase() throws Exception {
        userRepository.deleteAll();

        UserRegisterRequestDTO register = new UserRegisterRequestDTO(
                "Igor", "igor@gmail.com", "Strong123@"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated());

        LoginRequestDTO login = new LoginRequestDTO("igor@gmail.com", "Strong123@");

        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        refreshToken = JsonPath.read(response, "$.refreshToken");
    }

    @Test
    @DisplayName("Should Return Tokens When Refresh Token Is valid")
    void shouldReturnTokensWhenRefreshTokenIsValid() throws Exception {
        //arrange
        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO(refreshToken);

        //act
        mockMvc.perform(post("/api/v1/auth/refresh-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    @DisplayName("Should Return Unauthorized When Refresh Token Is Invalid")
    void shouldReturnUnauthorizedWhenRefreshTokenIsInvalid() throws Exception {
        //arrange
        RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("invalid-refresh-token");

        //act
        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
