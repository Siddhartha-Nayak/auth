package com.example.auth.service;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.LoginResponse;
import com.example.auth.dto.SigninRequest;
import com.example.auth.dto.SigninResponse;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.exception.UserAlreadyExistsException;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Step 5: business logic of the /signin route. */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public SigninResponse signin(SigninRequest request) {
        String username = request.username().trim();

        // 1. username must be unique
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException(username);
        }

        // 2. hash the password, never store plain text
        String hashed = passwordEncoder.encode(request.password());

        // 3. save to DB (Step 7)
        User saved = userRepository.save(new User(username, hashed));

        return new SigninResponse(saved.getId(), saved.getUsername(), saved.getCreatedAt(),
                "User created successfully");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String username = request.username().trim();
        User user = userRepository.findByUsername(username)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new LoginResponse(user.getId(), user.getUsername(), "Login successful");
    }
}
