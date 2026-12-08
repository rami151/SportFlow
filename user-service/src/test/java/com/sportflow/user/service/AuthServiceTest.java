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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtService = new JwtService("SportFlowTestJwtSecretKeyThatIsAtLeast32BytesLong!", 3600000);
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    @DisplayName("Register saves user with encoded password and returns valid JWT")
    void registerSuccess() {
        RegisterRequest req = new RegisterRequest("rami", "rami@sportflow.tn", "secret123", Role.ORGANIZER);
        when(userRepository.existsByUsername("rami")).thenReturn(false);
        when(userRepository.existsByEmail("rami@sportflow.tn")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse res = authService.register(req);

        assertThat(res.username()).isEqualTo("rami");
        assertThat(res.role()).isEqualTo(Role.ORGANIZER);
        assertThat(res.tokenType()).isEqualTo("Bearer");
        assertThat(jwtService.isTokenValid(res.token())).isTrue();
    }

    @Test
    @DisplayName("Register defaults role to ATHLETE when omitted")
    void registerDefaultsRole() {
        RegisterRequest req = new RegisterRequest("dhia", "dhia@sportflow.tn", "secret123", null);
        when(userRepository.existsByUsername("dhia")).thenReturn(false);
        when(userRepository.existsByEmail("dhia@sportflow.tn")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        AuthResponse res = authService.register(req);
        assertThat(res.role()).isEqualTo(Role.ATHLETE);
    }

    @Test
    @DisplayName("Register rejects duplicate username")
    void registerDuplicateUsername() {
        RegisterRequest req = new RegisterRequest("rami", "rami@sportflow.tn", "secret123", Role.ATHLETE);
        when(userRepository.existsByUsername("rami")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DuplicateUserException.class);
    }

    @Test
    @DisplayName("Login succeeds with valid password and validates generated token")
    void loginAndValidateSuccess() {
        User user = new User("rami", "rami@sportflow.tn", passwordEncoder.encode("secret123"), Role.ADMIN);
        when(userRepository.findByUsername("rami")).thenReturn(Optional.of(user));

        AuthResponse res = authService.login(new LoginRequest("rami", "secret123"));
        assertThat(res.token()).isNotBlank();

        TokenValidationResponse validation = authService.validateToken("Bearer " + res.token());
        assertThat(validation.valid()).isTrue();
        assertThat(validation.username()).isEqualTo("rami");
        assertThat(validation.role()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("Login fails with wrong password")
    void loginWrongPassword() {
        User user = new User("rami", "rami@sportflow.tn", passwordEncoder.encode("secret123"), Role.ATHLETE);
        when(userRepository.findByUsername("rami")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("rami", "wrongpass")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
