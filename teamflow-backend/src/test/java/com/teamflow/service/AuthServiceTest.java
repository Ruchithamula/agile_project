package com.teamflow.service;

import com.teamflow.dto.request.LoginRequest;
import com.teamflow.dto.request.RegisterRequest;
import com.teamflow.dto.response.AuthResponse;
import com.teamflow.entity.User;
import com.teamflow.enums.Role;
import com.teamflow.exception.ConflictException;
import com.teamflow.repository.UserRepository;
import com.teamflow.security.JwtTokenProvider;
import com.teamflow.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService unit tests")
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("alice");
        registerRequest.setEmail("alice@example.com");
        registerRequest.setPassword("secret123");
        registerRequest.setFullName("Alice Smith");

        savedUser = User.builder()
                .id(1L)
                .username("alice")
                .email("alice@example.com")
                .password("hashed")
                .fullName("Alice Smith")
                .role(Role.ADMIN)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("register – first user gets ADMIN role")
    void register_firstUser_becomesAdmin() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(userRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(tokenProvider.generateToken(1L, "alice", "alice@example.com")).thenReturn("jwt-token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getRole()).isEqualTo(Role.ADMIN);
        assertThat(response.getUsername()).isEqualTo("alice");
    }

    @Test
    @DisplayName("register – subsequent user gets MEMBER role")
    void register_subsequentUser_becomesMember() {
        User memberUser = User.builder()
                .id(2L).username("alice").email("alice@example.com")
                .password("hashed").role(Role.MEMBER).active(true).build();

        when(userRepository.existsByUsername(any())).thenReturn(false);
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.count()).thenReturn(5L);
        when(passwordEncoder.encode(any())).thenReturn("hashed");
        when(userRepository.save(any())).thenReturn(memberUser);
        when(tokenProvider.generateToken(anyLong(), anyString(), anyString())).thenReturn("jwt");

        AuthResponse response = authService.register(registerRequest);
        assertThat(response.getRole()).isEqualTo(Role.MEMBER);
    }

    @Test
    @DisplayName("register – throws ConflictException when username taken")
    void register_duplicateUsername_throwsConflict() {
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("alice");
    }

    @Test
    @DisplayName("register – throws ConflictException when email taken")
    void register_duplicateEmail_throwsConflict() {
        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("alice@example.com");
    }

    @Test
    @DisplayName("login – returns token on valid credentials")
    void login_validCredentials_returnsToken() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("alice");
        loginRequest.setPassword("secret123");

        UserPrincipal principal = new UserPrincipal(savedUser);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(tokenProvider.generateToken(auth)).thenReturn("jwt-token");
        when(userRepository.findById(1L)).thenReturn(Optional.of(savedUser));

        AuthResponse response = authService.login(loginRequest);
        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getUsername()).isEqualTo("alice");
    }

    @Test
    @DisplayName("login – throws BadCredentialsException on wrong password")
    void login_wrongPassword_throwsBadCredentials() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("alice");
        loginRequest.setPassword("wrong");

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BadCredentialsException.class);
    }
}
