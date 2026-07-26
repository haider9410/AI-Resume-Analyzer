package com.ai.Resume.analyser.configuration;

import com.ai.Resume.analyser.jwt.jwtService;
import com.ai.Resume.analyser.model.usersTable;
import com.ai.Resume.analyser.repository.usersTableRepo;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private usersTableRepo usersRepository;

    @Autowired
    private jwtService jwtService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        Map<String, Object> attributes = token.getPrincipal().getAttributes();

        String email = attributes.getOrDefault("email", "").toString();
        String name = attributes.getOrDefault("name", "").toString();

        if (email.isEmpty()) {
            response.sendRedirect("http://localhost:5173/login?error=true");
            return;
        }

        // Check if user exists, if not create one
        usersTable user = usersRepository.findById(email).orElse(null);
        if (user == null) {
            user = usersTable.builder()
                    .username(name)
                    .email(email)
                    .password(passwordEncoder.encode(UUID.randomUUID().toString())) // Random password for oauth users
                    .previousResults(false)
                    .build();
            usersRepository.save(user);
        }

        // Generate JWT token
        String jwtToken = jwtService.generateToken(email);

        // Add cookie
        ResponseCookie cookie = ResponseCookie.from("entrypasstoken", jwtToken)
                .path("/")
                .httpOnly(true)
                .maxAge(20 * 24 * 60 * 60)
                .sameSite("Strict")
                .secure(false) // Set to true in production with HTTPS
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        // Redirect to frontend
        response.sendRedirect("http://localhost:5173/");
    }
}
