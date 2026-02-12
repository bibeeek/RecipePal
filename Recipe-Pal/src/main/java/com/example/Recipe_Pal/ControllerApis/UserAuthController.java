package com.example.Recipe_Pal.ControllerApis;


import com.example.Recipe_Pal.Dtos.LoginDto;
import com.example.Recipe_Pal.Dtos.LoginResponseDto;
import com.example.Recipe_Pal.Dtos.SignUpDto;
import com.example.Recipe_Pal.Exceptions.ApiResponse;
import com.example.Recipe_Pal.Services.UserAuthServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserAuthController {

    private final UserAuthServices userAuthServices;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> signUp(@RequestBody SignUpDto signUpDto) {
        userAuthServices.SignUp(signUpDto);
        ApiResponse<?> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "User registered successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public LoginResponseDto login(@RequestBody LoginDto loginDto) {
        return userAuthServices.Login(loginDto);

    }
}
