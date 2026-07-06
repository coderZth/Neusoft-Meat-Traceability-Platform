package com.example.meattracebackend.controller;

import com.example.meattracebackend.common.ApiResponse;
import com.example.meattracebackend.dto.BatchCreateRequest;
import com.example.meattracebackend.entity.BatchRecord;
import com.example.meattracebackend.service.DemoDataService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
public class BatchController {
    private final DemoDataService demoDataService;

    public BatchController(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    @GetMapping("/{type}")
    public ApiResponse<List<BatchRecord>> list(@PathVariable String type) {
        try {
            return ApiResponse.ok(demoDataService.listBatches(type));
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @PostMapping("/{type}")
    public ApiResponse<BatchRecord> create(@PathVariable String type, @Valid @RequestBody BatchCreateRequest request) {
        try {
            return ApiResponse.ok(demoDataService.createBatch(type, request));
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @PostMapping("/{type}/import")
    public ApiResponse<List<BatchRecord>> importRows(@PathVariable String type, @Valid @RequestBody List<BatchCreateRequest> requests) {
        try {
            return ApiResponse.ok(demoDataService.importBatches(type, requests));
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @PutMapping("/{type}/{code}")
    public ApiResponse<BatchRecord> update(@PathVariable String type, @PathVariable String code, @Valid @RequestBody BatchCreateRequest request) {
        try {
            return ApiResponse.ok(demoDataService.updateBatch(type, code, request));
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }

    @DeleteMapping("/{type}/{code}")
    public ApiResponse<Boolean> delete(@PathVariable String type, @PathVariable String code) {
        try {
            return ApiResponse.ok(demoDataService.deleteBatch(type, code));
        } catch (RuntimeException error) {
            return ApiResponse.fail(error.getMessage());
        }
    }
}
