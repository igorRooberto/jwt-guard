package com.igor.jwt_guard.api.controller;

import com.igor.jwt_guard.api.dto.auth.request.LoginRequestDTO;
import com.igor.jwt_guard.api.dto.auth.request.UserRegisterRequestDTO;
import com.igor.jwt_guard.api.dto.auth.request.RefreshTokenRequestDTO;
import com.igor.jwt_guard.api.dto.auth.response.TokenResponseDTO;
import com.igor.jwt_guard.application.usecases.LoginUserUseCase;
import com.igor.jwt_guard.application.usecases.RefreshTokenUseCase;
import com.igor.jwt_guard.application.usecases.RegisterUseCase;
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

    private final RegisterUseCase registerUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody @Valid UserRegisterRequestDTO requestDTO){
        Long userId = registerUseCase.execute(requestDTO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/users/{userId}")
                .buildAndExpand(userId)
                .toUri();


        return ResponseEntity.created(location).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@RequestBody @Valid LoginRequestDTO loginRequestDTO){
        TokenResponseDTO tokenResponseDTO = loginUserUseCase.execute(loginRequestDTO);

        return ResponseEntity.ok(tokenResponseDTO);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<TokenResponseDTO> refreshToken(@RequestBody @Valid RefreshTokenRequestDTO request){
        TokenResponseDTO tokenResponseDTO = refreshTokenUseCase.execute(request);

        return ResponseEntity.ok(tokenResponseDTO);
    }
}
