package com.gamingsocial.service;

import com.gamingsocial.dto.request.LoginRequest;
import com.gamingsocial.dto.request.RegisterRequest;
import com.gamingsocial.dto.response.AuthResponse;
import com.gamingsocial.exception.BadRequestException;
import com.gamingsocial.exception.DuplicateResourceException;
import com.gamingsocial.exception.UnauthorizedException;
import com.gamingsocial.model.User;
import com.gamingsocial.repository.UserRepository;
import com.gamingsocial.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already taken: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .gamerTag(request.getGamerTag() != null ? request.getGamerTag() : request.getUsername())
            .build();

        user = userRepository.save(user);

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
            .username(user.getUsername())
            .password(user.getPasswordHash())
            .roles(user.getRole().name())
            .build();

        return AuthResponse.builder()
            .token(tokenProvider.generateToken(userDetails))
            .userId(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole().name())
            .avatarUrl(user.getAvatarUrl())
            .isNewUser(true)
            .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername())
            .orElseThrow(() -> new BadRequestException("User not found"));

        // Reject banned users before issuing a token
        if (Boolean.TRUE.equals(user.getIsBanned())) {
            throw new UnauthorizedException("Your account has been suspended. Contact support for assistance.");
        }

        return AuthResponse.builder()
            .token(tokenProvider.generateToken(userDetails))
            .userId(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .role(user.getRole().name())
            .avatarUrl(user.getAvatarUrl())
            .isNewUser(false)
            .build();
    }
}
