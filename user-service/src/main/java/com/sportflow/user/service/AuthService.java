package com.sportflow.user.service;

import com.sportflow.user.dto.AuthResponse;
import com.sportflow.user.dto.LoginRequest;
import com.sportflow.user.dto.RegisterRequest;
import com.sportflow.user.dto.TokenValidationResponse;
import com.sportflow.user.entity.Role;
import com.sportflow.user.entity.User;
import com.sportflow.user.exception.DuplicateUserException;
import com.sportflow.user.exception.InvalidCredentialsException;
import com.sportflow.user.repository.UserRepository;
import com.sportflow.user.security.JwtService;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateUserException("Username already exists: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateUserException("Email already registered: " + request.email());
        }

        Role role = request.role() != null ? request.role() : Role.ATHLETE;
        User user = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                role
        );

        User saved = userRepository.save(user);
        log.info("Registered user '{}' with role {}", saved.getUsername(), saved.getRole());

        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, saved.getUsername(), saved.getEmail(), saved.getRole());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .or(() -> userRepository.findByEmail(request.username()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        String token = jwtService.generateToken(user);
        log.info("User '{}' logged in successfully", user.getUsername());
        return new AuthResponse(token, user.getUsername(), user.getEmail(), user.getRole());
    }

    @Transactional(readOnly = true)
    public TokenValidationResponse validateToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new InvalidCredentialsException("Missing or invalid Authorization header");
        }
        String token = authorizationHeader.substring(7).trim();
        if (!jwtService.isTokenValid(token)) {
            throw new InvalidCredentialsException("Invalid or expired JWT token");
        }
        Claims claims = jwtService.parseClaims(token);
        return new TokenValidationResponse(
                true,
                claims.getSubject(),
                claims.get("role", String.class)
        );
    }
}
