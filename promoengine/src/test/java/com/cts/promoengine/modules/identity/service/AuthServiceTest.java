package com.cts.promoengine.modules.identity.service;

import com.cts.promoengine.modules.identity.dto.AuthDtos;
import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.identity.repository.CustomerProfileRepository;
import com.cts.promoengine.modules.identity.repository.UserRepository;
import com.cts.promoengine.security.JwtTokenProvider;
import com.cts.promoengine.security.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private AuthenticationManager authenticationManager;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(userRepository, customerProfileRepository,
                passwordEncoder, jwtTokenProvider, authenticationManager);
    }

    @Test
    void loginReturnsToken() {
        User user = User.builder()
                .userId(1L)
                .email("admin@promoengine.com")
                .name("Admin")
                .role(Role.ADMIN)
                .passwordHash("hashed")
                .build();
        given(userRepository.findByEmail("admin@promoengine.com")).willReturn(Optional.of(user));
        given(jwtTokenProvider.createToken(user.getEmail(), Set.of(user.getRole()))).willReturn("token");

        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest("admin@promoengine.com", "admin@123");
        var response = authService.login(request);

        assertThat(response.token()).isEqualTo("token");
        assertThat(response.role()).isEqualTo(Role.ADMIN);
        verify(jwtTokenProvider).createToken(any(), any());
    }
}

