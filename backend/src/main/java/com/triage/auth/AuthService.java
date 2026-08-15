package com.triage.auth;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.user.User;
import com.triage.user.UserRepository;
import com.triage.common.Role;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final DeveloperRepository developerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider,
                       UserRepository userRepository,
                       DeveloperRepository developerRepository,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userRepository = userRepository;
        this.developerRepository = developerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        String jwt = tokenProvider.generateToken(authentication);

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Long developerId = null;
        String name = user.getEmail();
        if (user.getRole() == Role.DEVELOPER) {
            Optional<Developer> devOpt = developerRepository.findByUserId(user.getId());
            if (devOpt.isPresent()) {
                developerId = devOpt.get().getId();
                name = devOpt.get().getDisplayName();
            }
        }

        return AuthResponse.builder()
                .token(jwt)
                .userId(user.getId())
                .email(user.getEmail())
                .name(name)
                .role(user.getRole())
                .developerId(developerId)
                .build();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email address already in use!");
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(true)
                .createdAt(Instant.now())
                .build();

        User savedUser = userRepository.save(user);

        Long developerId = null;
        if (request.getRole() == Role.DEVELOPER) {
            Developer developer = Developer.builder()
                    .user(savedUser)
                    .displayName(request.getName())
                    .isActive(true)
                    .joinedAt(Instant.now())
                    .build();
            Developer savedDev = developerRepository.save(developer);
            developerId = savedDev.getId();
        }

        return AuthResponse.builder()
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .name(request.getName())
                .role(savedUser.getRole())
                .developerId(developerId)
                .build();
    }
}
