package com.farmatrade.billing.controller;

import com.farmatrade.billing.dto.LoginRequest;
import com.farmatrade.billing.dto.LoginResponse;
import com.farmatrade.billing.dto.RegisterRequest;
import com.farmatrade.billing.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest request) {

        System.out.println("========== REGISTER REQUEST ==========");
        System.out.println("Name     : " + request.getFullName());
        System.out.println("Email    : " + request.getEmail());
        System.out.println("Password : " + request.getPassword());
        System.out.println("Role     : " + request.getRole());

        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
