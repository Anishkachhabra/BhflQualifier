package com.bajajQualifier.bajajfhealth.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.bajajQualifier.bajajfhealth.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String EMAIL = "anishka0112.be23@chitkara.edu.in";

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAll(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.badRequest().body(
                new ApiResponse<>(false, EMAIL, null)
        );
    }
}
