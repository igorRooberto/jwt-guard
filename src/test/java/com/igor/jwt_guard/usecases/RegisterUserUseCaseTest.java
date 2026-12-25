package com.igor.jwt_guard.usecases;

import com.igor.jwt_guard.domain.dto.user.request.UserRegisterRequestDTO;
import com.igor.jwt_guard.domain.entities.User;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.exception.custom.ConflictException;
import com.igor.jwt_guard.repositories.UserRepository;
import jakarta.persistence.Table;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegisterUserUseCaseTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private RegisterUserUseCase registerUserUseCase;
    private UserRegisterRequestDTO registerRequestDTO;


    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        registerUserUseCase = new RegisterUserUseCase(userRepository, passwordEncoder);

        registerRequestDTO = new UserRegisterRequestDTO(
                "Igor",
                "igor@gmail.com",
                "Igor12345@"
        );
    }

    @Test
    @DisplayName("Should Register User Successfully")
    void shouldRegisterUserSuccessfully(){
       //arrange
        String expectedCleanEmail = registerRequestDTO.email().trim().toLowerCase(Locale.ROOT);

       when(userRepository.existsByEmail(expectedCleanEmail)).thenReturn(false);
       when(passwordEncoder.encode(registerRequestDTO.password())).thenReturn("ENCRYPTED-PASSWORD");
       when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User userToSave = invocation.getArgument(0);
            return User.builder()
                    .id(1L)
                    .name(userToSave.getName())
                    .email(userToSave.getEmail())
                    .password(userToSave.getPassword())
                    .userRole(userToSave.getUserRole())
                    .build();
        });

       //act
        Long resultUserId = registerUserUseCase.execute(registerRequestDTO);

       //assert
        assertNotNull(resultUserId);
        assertEquals(1L, resultUserId);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();
        assertEquals(expectedCleanEmail, capturedUser.getEmail());
        assertEquals("ENCRYPTED-PASSWORD", capturedUser.getPassword());
        assertEquals(UserRole.USER, capturedUser.getUserRole());
    }

    @Test
    @DisplayName("Should Throw ConflictException When Email Already Exists")
    void shouldThrowExceptionWhenEmailAlreadyExists(){
        //arrange
        String expectedCleanEmail = registerRequestDTO.email().trim().toLowerCase(Locale.ROOT);
        when(userRepository.existsByEmail(expectedCleanEmail)).thenReturn(true);

        //act
        ConflictException exception = assertThrows(ConflictException.class, () -> registerUserUseCase.execute(registerRequestDTO));

        //assert
        assertEquals("Email already registered.", exception.getMessage());
    }
}