package com.igor.jwt_guard.infrastructure.security.filters;

import com.igor.jwt_guard.infrastructure.security.jwt.TokenPayload;
import com.igor.jwt_guard.api.exception.custom.UnauthorizedException;
import com.igor.jwt_guard.infrastructure.security.jwt.JwtProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JwtSecurityFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        Optional<String> token = recoverToken(request);

        if(token.isPresent()){
            try{
                TokenPayload tokenPayload = jwtProvider.validateAccessToken(token.get());
                authenticateUser(tokenPayload);
            }catch (UnauthorizedException ex){
                handlerExceptionResolver.resolveException(request, response, null, ex);
                return;
            }

        }

        filterChain.doFilter(request, response);
    }

    private Optional<String> recoverToken(HttpServletRequest request){
        var authorization = request.getHeader("Authorization");

        if(authorization == null || !authorization.startsWith("Bearer ")){
            return Optional.empty();
        }

        return Optional.of(authorization.substring(7).trim());
    }

    private void authenticateUser(TokenPayload tokenPayload){
        var authorities = List.of(new SimpleGrantedAuthority(tokenPayload.userRole()));

        var authentication = new UsernamePasswordAuthenticationToken(
                tokenPayload.subject(),
                null,
                authorities
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
