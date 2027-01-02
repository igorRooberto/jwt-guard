package com.igor.jwt_guard.api.integration;

import com.igor.jwt_guard.TestcontainersConfiguration;
import com.igor.jwt_guard.api.dto.auth.request.UserRegisterRequestDTO;
import com.igor.jwt_guard.infrastructure.persistence.repositories.UserRepository;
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

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
public class RegisterIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should Return Created When Register Data Is Invalid")
    void shouldReturnCreatedWhenRegisterDataIsValid() throws Exception {
        //arrange
        UserRegisterRequestDTO userRegisterRequestDTO = new UserRegisterRequestDTO(
                "Igor", "igor@gmail.com", "Strong123@"
        );

        //act
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRegisterRequestDTO)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/users/1")));

        //assert
        assertEquals(1, userRepository.count());
    }

    @Test
    @DisplayName("Should Return Bad Request When Register Data Is Invalid")
    void shouldReturnBadRequestWhenRegisterDataIsInvalid() throws Exception {
        // arrange
        UserRegisterRequestDTO request = new UserRegisterRequestDTO(
                "", "invalid-email", "");

        // act
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        // assert
        assertEquals(0, userRepository.count());
    }

    @Test
    @DisplayName("Should return Conflict when email already exists")
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {
        // arrange
        UserRegisterRequestDTO request = new UserRegisterRequestDTO(
                "Igor", "igor@email.com", "Senha@123");
        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        // act
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict());

        //assert
        assertEquals(1, userRepository.count());
    }


}
