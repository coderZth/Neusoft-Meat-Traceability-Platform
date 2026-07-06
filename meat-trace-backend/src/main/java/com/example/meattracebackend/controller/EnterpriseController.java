package com.example.meattracebackend.controller;

import com.example.meattracebackend.common.ApiResponse;
import com.example.meattracebackend.entity.Enterprise;
import com.example.meattracebackend.service.DemoDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/enterprises")
public class EnterpriseController {
    private final DemoDataService demoDataService;

    public EnterpriseController(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    @GetMapping
    public ApiResponse<List<Enterprise>> list() {
        return ApiResponse.ok(demoDataService.listEnterprises());
    }
}
