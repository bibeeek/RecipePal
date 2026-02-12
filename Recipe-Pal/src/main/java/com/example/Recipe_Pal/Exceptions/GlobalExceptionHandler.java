package com.example.Recipe_Pal.Exceptions;


import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<?>>handleUserNameNotFoundException(UsernameNotFoundException ex ){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(
                404,
                ex.getMessage(),
                LocalDateTime.now(),
                null
        ));
    }
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<?>>handleAuthenticationException(AuthenticationException ex ){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>(
                401,
                ex.getMessage(),
                LocalDateTime.now(),
                null
        ));
    }


    @ExceptionHandler(JwtException.class)
    public ResponseEntity<ApiResponse<?>>handleJwtException(JwtException ex ){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>(
                401,
                ex.getMessage(),
                LocalDateTime.now(),
                null
        ));
    }



    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>>handleNotFound(ResourceNotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(404,ex.getMessage(),LocalDateTime.now(),null));

    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<?>>handleBadRequest(BadRequestException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(400,ex.getMessage(),LocalDateTime.now(),null));

    }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<?>>badcreds(BadCredentialsException exception){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(
                400,
                exception.getMessage(),
                LocalDateTime.now(),
                null
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>>handleGeneric(Exception ex){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>(505,ex.getMessage(), LocalDateTime.now(),null));
    }
}
