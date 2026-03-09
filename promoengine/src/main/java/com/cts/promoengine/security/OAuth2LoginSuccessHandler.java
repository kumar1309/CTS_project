package com.cts.promoengine.security;

import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.identity.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = Optional.ofNullable((String) oAuth2User.getAttributes().get("email"))
                .orElseGet(oAuth2User::getName);
        String name = Optional.ofNullable((String) oAuth2User.getAttributes().get("name"))
                .orElse("Google User");

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User u = User.builder()
                    .email(email)
                    .name(name)
                    .role(Role.CUSTOMER)
                    .createdAt(LocalDateTime.now())
                    .passwordHash("") // not used for OAuth2
                    .build();
            return userRepository.save(u);
        });

        String token = jwtTokenProvider.createToken(user.getEmail(), Set.of(user.getRole()));
        String target = frontendUrl + "/oauth2/success?token=" +
                URLEncoder.encode(token, StandardCharsets.UTF_8);

        log.info("OAuth2 login successful for {}, redirecting to {}", email, target);
        response.sendRedirect(target);
    }
}

