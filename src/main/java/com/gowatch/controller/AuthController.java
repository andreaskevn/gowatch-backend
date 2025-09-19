package com.gowatch.controller;

import com.gowatch.dto.UserLoginRequest;
import com.gowatch.dto.UserRegisterRequest;
import com.gowatch.dto.UserResponse;
import com.gowatch.service.UserService;
import com.gowatch.security.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody UserRegisterRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody UserLoginRequest request, HttpServletResponse response) throws Exception {
        return ResponseEntity.ok(userService.login(request, response));
    }
}
