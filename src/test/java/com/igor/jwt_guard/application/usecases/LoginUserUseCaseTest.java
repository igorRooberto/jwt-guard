package com.igor.jwt_guard.application.usecases;

import com.igor.jwt_guard.application.usecases.LoginUserUseCase;
import com.igor.jwt_guard.api.dto.auth.request.LoginRequestDTO;
import com.igor.jwt_guard.api.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.domain.entities.User;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.security.jwt.JwtProvider;
import com.igor.jwt_guard.infrastructure.persistence.repositories.UserRepository;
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

    private UserRepository userRepository;
    private JwtProvider jwtProvider;
    private PasswordEncoder passwordEncoder;
    private LoginUserUseCase loginUserUseCase;
    private LoginRequestDTO loginRequestDTO;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        jwtProvider = mock(JwtProvider.class);
        passwordEncoder = mock(PasswordEncoder.class);

        loginUserUseCase = new LoginUserUseCase(userRepository, passwordEncoder, jwtProvider);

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

        when(userRepository.findByEmail(cleanEmail)).thenReturn(Optional.of(userSaved));
        when(passwordEncoder.matches(loginRequestDTO.password(), userSaved.getPassword())).thenReturn(true);
        when(jwtProvider.generateAccessToken(userSaved.getId(), userSaved.getUserRole())).thenReturn("ACCESS-TOKEN");
        when(jwtProvider.generateRefreshToken(userSaved.getId(), userSaved.getUserRole())).thenReturn("REFRESH-TOKEN");

        //act
        TokenResponseDTO tokenResponseDTO = loginUserUseCase.execute(loginRequestDTO);

        //assert
        assertNotNull(tokenResponseDTO);
        assertEquals("ACCESS-TOKEN", tokenResponseDTO.accessToken());
        assertEquals("REFRESH-TOKEN", tokenResponseDTO.refreshToken());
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