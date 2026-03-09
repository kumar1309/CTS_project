package com.cts.promoengine.modules.identity.service;

import com.cts.promoengine.common.exception.BusinessException;
import com.cts.promoengine.modules.identity.dto.AuthDtos;
import com.cts.promoengine.modules.identity.entity.CustomerProfile;
import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.identity.repository.CustomerProfileRepository;
import com.cts.promoengine.modules.identity.repository.UserRepository;
import com.cts.promoengine.security.JwtTokenProvider;
import com.cts.promoengine.security.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));

        String token = jwtTokenProvider.createToken(user.getEmail(), Set.of(user.getRole()));
        log.info("User {} logged in with role {}", user.getEmail(), user.getRole());
        return new AuthDtos.AuthResponse(token, user.getName(), user.getRole());
    }

    public void createAdminIfNotExists() {
        String adminEmail = "admin@promoengine.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = User.builder()
                    .name("System Admin")
                    .email(adminEmail)
                    .passwordHash(passwordEncoder.encode("admin@123"))
                    .role(Role.ADMIN)
                    .createdAt(LocalDateTime.now())
                    .build();
            userRepository.save(admin);
            log.info("Default admin user created with email {}", adminEmail);
        }
    }

    public void signupCustomer(AuthDtos.CustomerSignupRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email already registered");
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();
        userRepository.save(user);

        CustomerProfile profile = CustomerProfile.builder()
                .user(user)
                .age(request.age())
                .build();
        customerProfileRepository.save(profile);

        log.info("Customer profile created for {}", request.email());
    }

    public void createStaffUser(AuthDtos.AdminCreateUserRequest request) {
        if (request.role() == Role.CUSTOMER) {
            throw new BusinessException("Staff user cannot have CUSTOMER role");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email already registered");
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role())
                .createdAt(LocalDateTime.now())
                .build();
        userRepository.save(user);

        log.info("Staff user created: {} with role {}", request.email(), request.role());
    }
}

