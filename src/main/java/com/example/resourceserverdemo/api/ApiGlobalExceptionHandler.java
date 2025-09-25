package com.example.resourceserverdemo.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class ApiGlobalExceptionHandler extends ResponseEntityExceptionHandler
{

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiBody<Void>> handleException(Exception e)
    {
        log.error("Exception: ", e);
        return ResponseEntity.ok(ApiBody.failure(500, e.getMessage()));
    }
}