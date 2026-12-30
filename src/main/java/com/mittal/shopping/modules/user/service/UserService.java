package com.mittal.shopping.modules.user.service;

import com.mittal.shopping.common.email.EmailService;
import com.mittal.shopping.common.exception.BusinessException;
import com.mittal.shopping.common.exception.ResourceNotFoundException;
import com.mittal.shopping.common.exception.UnauthorizedException;
import com.mittal.shopping.common.security.JwtUtil;
import com.mittal.shopping.modules.auth.enums.Role;
import com.mittal.shopping.modules.user.dto.LoginRequest;
import com.mittal.shopping.modules.user.dto.UserRegisterRequest;
import com.mittal.shopping.modules.user.dto.UserResponse;
import com.mittal.shopping.modules.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.mittal.shopping.modules.user.entity.User;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public String loginUser(LoginRequest request) {

        String email = request.getEmail();

        log.debug("login attempt for the email: {}", request.getEmail());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Authentication failed: account not found");
                    return new UnauthorizedException("Invalid credentials");
                });

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            log.warn("Authentication failed: invalid credentials");

            throw new UnauthorizedException("Invalid credentials");
        }

        log.info("User authenticated successfully. userId={}", user.getId());

        return jwtUtil.generateToken(user.getEmail());
    }

    public UserResponse registerUser(UserRegisterRequest request) {

        log.info("Registration attempt for the email: {}", request.getEmail());

        if(userRepository.findByEmail(request.getEmail()).isPresent()) {
            log.warn("Registration failed, user already exists: {}", request.getEmail());
            throw new BusinessException("Email already exists");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        // Save user to the database
        userRepository.save(user);

        log.info("User registered successfully. userId={}", user.getId());

        // Sent welcome email
        try {
            emailService.sendEmail(
                    user.getEmail(),
                    "Welcome to shopping app",
                    "Hello " + user.getName() + ",\n\n" +
                            "Welcome to shopping app!\n" +
                            "Your account has been successfully created.\n\n" +
                            "Happy shopping!\n" +
                            "Shopping team app"
            );

            log.info("Welcome email sent successfully, userid={}", user.getId());
        }
        catch (Exception ex) {
            log.error("Failed to send welcome email: userid={}", user.getId(), ex);
        }

        return mapToResponse(user);

    }

    public UserResponse getUserByEmail(String email) {

        log.info("Adding item to cart for email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new ResourceNotFoundException("User Not Found, Email: " + email)
                );

        return mapToResponse(user);

    }

    public List<UserResponse> getAllUsers() {

        List<User> users = userRepository.findAll();

        List<UserResponse> responses = new ArrayList<>();

        for (User user : users) {
            responses.add(mapToResponse(user));
        }

        return responses;

    }

    public UserResponse mapToResponse(User user) {

        return UserResponse
                .builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();

    }

}
