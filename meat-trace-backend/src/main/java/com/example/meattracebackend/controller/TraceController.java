package com.example.meattracebackend.controller;

import com.example.meattracebackend.common.ApiResponse;
import com.example.meattracebackend.dto.TraceCodeCreateRequest;
import com.example.meattracebackend.entity.TraceCode;
import com.example.meattracebackend.service.DemoDataService;
import com.example.meattracebackend.vo.TraceDetailResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/trace")
public class TraceController {
    private final DemoDataService demoDataService;

    public TraceController(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    @GetMapping("/codes")
    public ApiResponse<List<TraceCode>> codes() {
        try {
            return ApiResponse.ok(demoDataService.listTraceCodes());
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @PostMapping("/codes")
    public ApiResponse<TraceCode> create(@Valid @RequestBody TraceCodeCreateRequest request) {
        try {
            return ApiResponse.ok(demoDataService.createTraceCode(request));
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @DeleteMapping("/codes/{traceCode}")
    public ApiResponse<Boolean> delete(@PathVariable String traceCode) {
        try {
            return ApiResponse.ok(demoDataService.deleteTraceCode(traceCode));
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @GetMapping("/{traceCode}")
    public ApiResponse<TraceDetailResponse> detail(@PathVariable String traceCode) {
        try {
            return ApiResponse.ok(demoDataService.traceDetail(traceCode));
        } catch (RuntimeException error) {
            return ApiResponse.fail("未查询到该溯源码");
        }
    }
}
