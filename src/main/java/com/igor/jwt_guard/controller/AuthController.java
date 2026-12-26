package com.igor.jwt_guard.controller;

import com.igor.jwt_guard.domain.dto.auth.request.LoginRequestDTO;
import com.igor.jwt_guard.domain.dto.auth.request.UserRegisterRequestDTO;
import com.igor.jwt_guard.domain.dto.token.request.RefreshTokenRequest;
import com.igor.jwt_guard.domain.dto.token.response.TokenResponse;
import com.igor.jwt_guard.usecases.LoginUserUseCase;
import com.igor.jwt_guard.usecases.RefreshTokenUseCase;
import com.igor.jwt_guard.usecases.RegisterUserUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody @Valid UserRegisterRequestDTO requestDTO){
        Long userId = registerUserUseCase.execute(requestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/users/{userId}")
                .buildAndExpand(userId)
                .toUri();


        return ResponseEntity.created(location).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequestDTO loginRequestDTO){
        TokenResponse tokenResponse = loginUserUseCase.execute(loginRequestDTO);

        return ResponseEntity.ok(tokenResponse);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<TokenResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest request){
        TokenResponse tokenResponse = refreshTokenUseCase.execute(request);

        return ResponseEntity.ok(tokenResponse);
    }
}
