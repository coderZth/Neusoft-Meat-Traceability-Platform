package com.example.meattracebackend.controller;

import com.example.meattracebackend.common.ApiResponse;
import com.example.meattracebackend.dto.LoginRequest;
import com.example.meattracebackend.dto.RegisterRequest;
import com.example.meattracebackend.service.DemoDataService;
import com.example.meattracebackend.vo.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final DemoDataService demoDataService;

    public AuthController(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            return ApiResponse.ok(demoDataService.login(request.username(), request.password(), request.role()));
        } catch (IllegalArgumentException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @PostMapping("/register")
    public ApiResponse<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            return ApiResponse.ok(demoDataService.register(request));
        } catch (IllegalArgumentException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @GetMapping("/me")
    public ApiResponse<LoginResponse> me(@RequestHeader(value = "Authorization", defaultValue = "") String authorization) {
        try {
            return ApiResponse.ok(demoDataService.findByToken(authorization.replace("Bearer ", "")));
        } catch (IllegalArgumentException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @PostMapping("/logout")
    public ApiResponse<Boolean> logout(@RequestHeader(value = "Authorization", defaultValue = "") String authorization) {
        return ApiResponse.ok(demoDataService.logout(authorization.replace("Bearer ", "")));
    }
}
