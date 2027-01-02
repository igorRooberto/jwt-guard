package com.igor.jwt_guard.application.usecases;

import com.igor.jwt_guard.api.dto.auth.request.LoginRequestDTO;
import com.igor.jwt_guard.api.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.domain.entities.User;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.security.jwt.JwtProvider;
import com.igor.jwt_guard.infrastructure.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class LoginUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public TokenResponseDTO execute(LoginRequestDTO requestDTO){

        String cleanEmail = requestDTO.email().trim().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(cleanEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if(!passwordEncoder.matches(requestDTO.password(), user.getPassword())){
            throw new UnauthorizedException("Invalid email or password");
        }

        String accessToken = jwtProvider.generateAccessToken(user.getId(), user.getUserRole());
        String refreshToken = jwtProvider.generateRefreshToken(user.getId(), user.getUserRole());

        return new TokenResponseDTO(accessToken, refreshToken);
    }
}
