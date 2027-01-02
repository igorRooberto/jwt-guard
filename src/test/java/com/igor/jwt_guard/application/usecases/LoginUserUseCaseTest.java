package com.igor.jwt_guard.application.usecases;

import com.igor.jwt_guard.api.dto.auth.request.LoginRequestDTO;
import com.igor.jwt_guard.api.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.domain.entities.User;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.persistence.repositories.UserRepository;
import com.igor.jwt_guard.infrastructure.security.jwt.TokenManager;
import com.igor.jwt_guard.infrastructure.security.jwt.TokenPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Locale;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginUserUseCaseTest {

    private UserRepository userRepository = mock(UserRepository.class);;
    private TokenManager tokenManager = mock(TokenManager.class);
    private PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private LoginUserUseCase loginUserUseCase = new LoginUserUseCase(userRepository, passwordEncoder, tokenManager);;

    private LoginRequestDTO loginRequestDTO;

    @BeforeEach
    void setUp() {
        loginRequestDTO = new LoginRequestDTO("Igor@gmail.com", "Igor12345@");
    }

    @Test
    @DisplayName("Should login successfully and return tokens")
    void shouldLoginSuccessfullyAndReturnTokens(){
        //arrange
        String cleanEmail = loginRequestDTO.email().trim().toLowerCase(Locale.ROOT);
        User userSaved = User.builder()
                .id(1L)
                .email("igor@email.com")
                .password("ENCRYPTED-PASSWORD")
                .userRole(UserRole.USER)
                .build();

        TokenPair tokenPair = new TokenPair("access-token", "refresh-token");

        when(userRepository.findByEmail(cleanEmail)).thenReturn(Optional.of(userSaved));
        when(passwordEncoder.matches(loginRequestDTO.password(), userSaved.getPassword())).thenReturn(true);
        when(tokenManager.issueTokens(userSaved)).thenReturn(tokenPair);

        //act
        TokenResponseDTO tokenResponseDTO = loginUserUseCase.execute(loginRequestDTO);

        //assert
        assertNotNull(tokenResponseDTO);
        assertEquals("access-token", tokenResponseDTO.accessToken());
        assertEquals("refresh-token", tokenResponseDTO.refreshToken());
    }

    @Test
    @DisplayName("Should throw unauthorized exception when email is not found")
    void shouldThrowUnauthorizedExceptionWhenEmailIsNotFound(){
        //arrange
        String cleanEmail = loginRequestDTO.email().trim().toLowerCase(Locale.ROOT);

        when(userRepository.findByEmail(cleanEmail)).thenReturn(Optional.empty());

        //act
        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> loginUserUseCase.execute(loginRequestDTO));

        //assert
        assertEquals("Invalid email or password", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw unauthorized exception when password is wrong")
    void shouldThrowUnauthorizedExceptionWhenPasswordIsWrong(){
        //arrange
        String cleanEmail = loginRequestDTO.email().trim().toLowerCase(Locale.ROOT);
        User userSaved = User.builder()
                .id(1L)
                .email("igor@email.com")
                .password("ENCRYPTED-PASSWORD")
                .userRole(UserRole.USER)
                .build();

        when(userRepository.findByEmail(cleanEmail)).thenReturn(Optional.of(userSaved));
        when(passwordEncoder.matches(loginRequestDTO.password(), userSaved.getPassword())).thenReturn(false);

        //act
        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> loginUserUseCase.execute(loginRequestDTO));

        //assert
        assertEquals("Invalid email or password", exception.getMessage());
    }
}