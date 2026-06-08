package com.example.bai1.service;

import com.example.bai1.dto.AuthResponse;
import com.example.bai1.dto.LoginRequest;
import com.example.bai1.dto.RefreshTokenRequest;
import com.example.bai1.model.Employee;
import com.example.bai1.model.Token;
import com.example.bai1.model.TokenType;
import com.example.bai1.repository.EmployeeRepository;
import com.example.bai1.repository.TokenRepository;
import io.jsonwebtoken.JwtException;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            EmployeeRepository employeeRepository,
            TokenRepository tokenRepository,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.employeeRepository = employeeRepository;
        this.tokenRepository = tokenRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        Employee employee = employeeRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        String accessToken = jwtService.generateAccessToken(employee);
        String refreshToken = jwtService.generateRefreshToken(employee);

        saveToken(accessToken, TokenType.ACCESS, employee);
        saveToken(refreshToken, TokenType.REFRESH, employee);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        Token storedToken = tokenRepository.findByTokenValue(request.refreshToken())
                .filter(token -> token.getTokenType() == TokenType.REFRESH)
                .filter(token -> !token.isRevoked())
                .filter(token -> !token.isExpired())
                .orElseThrow(() -> new IllegalArgumentException("Refresh token is invalid"));

        Employee employee = storedToken.getEmployee();
        try {
            if (jwtService.isTokenValid(request.refreshToken(), employee)) {
                String newAccessToken = jwtService.generateAccessToken(employee);
                saveToken(newAccessToken, TokenType.ACCESS, employee);

                return new AuthResponse(newAccessToken, request.refreshToken());
            }

            storedToken.setExpired(true);
            tokenRepository.save(storedToken);
            throw new IllegalArgumentException("Refresh token has expired");
        } catch (JwtException | IllegalArgumentException exception) {
            storedToken.setExpired(true);
            tokenRepository.save(storedToken);
            throw new IllegalArgumentException("Refresh token has expired");
        }
    }

    @Transactional
    public void logout(Employee employee) {
        List<Token> revokedTokens = tokenRepository.findAllValidTokensByEmployeeId(employee.getId()).stream()
                .peek(token -> token.setRevoked(true))
                .peek(token -> token.setExpired(true))
                .toList();

        tokenRepository.saveAll(revokedTokens);
        SecurityContextHolder.clearContext();
    }

    private void saveToken(String tokenValue, TokenType tokenType, Employee employee) {
        tokenRepository.save(Token.builder()
                .tokenValue(tokenValue)
                .tokenType(tokenType)
                .revoked(false)
                .expired(false)
                .employee(employee)
                .build());
    }
}
