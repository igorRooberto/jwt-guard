package com.igor.jwt_guard.application.usecases;

import com.igor.jwt_guard.api.dto.auth.request.UserRegisterRequestDTO;
import com.igor.jwt_guard.domain.entities.User;
import com.igor.jwt_guard.domain.enums.UserRole;
import com.igor.jwt_guard.api.exception.custom.ConflictException;
import com.igor.jwt_guard.infrastructure.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegisterUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Long execute(UserRegisterRequestDTO requestDTO){
        String cleanEmail = requestDTO.email().trim().toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(cleanEmail)){
            throw new ConflictException("Email already registered.");
        }

        String encryptedPassword = passwordEncoder.encode(requestDTO.password());

        User user = User.builder()
                .name(requestDTO.name())
                .email(cleanEmail)
                .password(encryptedPassword)
                .userRole(UserRole.USER)
                .build();

        User userSaved = userRepository.save(user);
        return userSaved.getId();
    }


}
