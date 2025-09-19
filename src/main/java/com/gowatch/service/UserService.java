package com.gowatch.service;

import com.gowatch.dto.UserLoginRequest;
import com.gowatch.dto.UserRegisterRequest;
import com.gowatch.dto.UserResponse;
import com.gowatch.entity.User;
import com.gowatch.repository.UserRepository;
import com.gowatch.security.JwtUtil;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import jakarta.servlet.http.Cookie;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserResponse register(UserRegisterRequest request) {
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());

        userRepository.save(user);

        String token;
        try {
            token = JwtUtil.generateToken(user.getEmail());
        } catch (Exception e) {
            throw new RuntimeException("Gagal generate token", e);
        }

        return new UserResponse(user.getUser_id(),
                user.getEmail(),
                user.getName(),
                token
        );
    }

    public UserResponse login(UserLoginRequest request, HttpServletResponse response) throws Exception {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        System.out.println("user dari login" + user);

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Password salah");
        }

        String token = JwtUtil.generateToken(user.getEmail());
        Cookie cookie = new Cookie ("jwt", token);
        cookie.setHttpOnly(true);
//        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(24 * 60 * 60);
        response.addCookie(cookie);

        return new UserResponse(
                user.getUser_id(),
                user.getEmail(),
                user.getName(),
                token
        );
    }
}
