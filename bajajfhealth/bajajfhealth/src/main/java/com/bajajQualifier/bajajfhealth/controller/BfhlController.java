package com.bajajQualifier.bajajfhealth.controller;

import com.bajajQualifier.bajajfhealth.dto.ApiResponse;
import com.bajajQualifier.bajajfhealth.service.BfhlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class BfhlController {
    private final BfhlService service;
    private static final String EMAIL = "anishka0112.be23@chitkara.edu.in";

    public BfhlController(BfhlService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(
                new ApiResponse<>(true, EMAIL, null)
        );
    }

    @PostMapping("/bfhl")
    public ResponseEntity<?> bfhl(@RequestBody Map<String, Object> body) {
        Object data = service.process(body);
        return ResponseEntity.ok(
                new ApiResponse<>(true, EMAIL, data)
        );
    }
}
