package com.farmatrade.billing.controller;

import com.farmatrade.billing.dto.LoginRequest;
import com.farmatrade.billing.dto.LoginResponse;
import com.farmatrade.billing.dto.RegisterRequest;
import com.farmatrade.billing.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest request) {

        log.info("Registration request received for email: {}", request.getEmail());

        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {

        log.info("Login request received for email: {}", request.getEmail());

        return authService.login(request);
    }
}
