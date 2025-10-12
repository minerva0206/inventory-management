package com.inventory.management.system.controller;

import com.inventory.management.system.dto.UserRequestDto;
import com.inventory.management.system.dto.UserResponseDto;
import com.inventory.management.system.entity.User;
import com.inventory.management.system.repository.UserRepository;
import com.inventory.management.system.security.JwtUtil;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    private ModelMapper modelMapper = new ModelMapper();

    // -------------------- REGISTER --------------------
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@RequestBody UserRequestDto requestDto) {
        if (userRepository.findByEmail(requestDto.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        User user = new User();
        user.setEmail(requestDto.getEmail());
        user.setPassword(passwordEncoder.encode(requestDto.getPassword()));

        // CRITICAL: Set role, defaulting to ROLE_CUSTOMER if not provided
        // This allows registration requests to specify ROLE_ADMIN if needed,
        // otherwise it saves the user as a basic customer.
        user.setRole(requestDto.getRole() != null ? requestDto.getRole() : "ROLE_CUSTOMER");

        User savedUser = userRepository.save(user);

        UserResponseDto responseDto = modelMapper.map(savedUser, UserResponseDto.class);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    // -------------------- LOGIN --------------------
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserRequestDto requestDto) {
        try {
            // 1. Authenticate user credentials
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requestDto.getEmail(), requestDto.getPassword())
            );

            // 2. Fetch the full User object to get the stored role (e.g., ROLE_ADMIN or ROLE_CUSTOMER)
            User authenticatedUser = userRepository.findByEmail(requestDto.getEmail())
                    .orElseThrow(() -> new RuntimeException("Authenticated user not found in DB"));

            // 3. Generate token using email and the stored role
            String token = jwtUtil.generateToken(
                    authenticatedUser.getEmail(),
                    authenticatedUser.getRole()
            );

            // 4. Return the JWT token
            return ResponseEntity.ok(token);

        } catch (AuthenticationException e) {
            // Catch specific authentication failures (bad credentials)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
        } catch (Exception e) {
            // Catch other unexpected errors
            System.err.println("Login Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An internal server error occurred during login.");
        }
    }
}
