package com.yuktha.incidentservice;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest req) {
        if (users.existsByEmail(req.email())) {
            throw new EmailAlreadyExistsException();        }
        User user = new User();
        user.setName(req.name());
        user.setEmail(req.email());
        user.setPassword(encoder.encode(req.password()));
        user.setRole("CLIENT");
        User saved = users.save(user);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail(), saved.getRole());
    }

    public LoginResponse login(LoginRequest req) {
        User user = users.findByEmail(req.email())
                .orElseThrow(InvalidCredentialsException::new);
        if (!encoder.matches(req.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        String token = jwtService.generateToken(user);
        return new LoginResponse(token,
                new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()));
    }
}