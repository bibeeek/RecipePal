package com.example.Recipe_Pal.Exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor

public class ApiResponse<T> {

    private int status;
    private String message;
    private LocalDateTime localDateTime;
    private T data;

    
  
}
