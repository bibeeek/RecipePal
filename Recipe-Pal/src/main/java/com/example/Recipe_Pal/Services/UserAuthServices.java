package com.example.Recipe_Pal.Services;


import com.example.Recipe_Pal.Dtos.LoginDto;
import com.example.Recipe_Pal.Dtos.LoginResponseDto;
import com.example.Recipe_Pal.Dtos.SignUpDto;
import com.example.Recipe_Pal.Entity.User;
import com.example.Recipe_Pal.Exceptions.ResourceNotFoundException;
import com.example.Recipe_Pal.Repository.UserRepository;
import com.example.Recipe_Pal.SecurityConfig.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.FileNameMap;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserAuthServices {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthUtil authUtil;
    @Autowired
    private final AuthenticationManager authenticationManager;



    public void SignUp(SignUpDto signUpDto){

        try{

            if(userRepository.existsByEmail(signUpDto.getEmail())){
                throw  new ResourceNotFoundException("User Already Exists With This Email");
            }
            if (userRepository.existsByUserName(signUpDto.getUserName().toUpperCase())){
                throw new ResourceNotFoundException("UserName Already Taken");
            }
            if (signUpDto.getUserName()==null||signUpDto.getEmail()==null||signUpDto.getPassWord()==null){
                throw new ResourceNotFoundException("Fields Cant be null");
            }

            String encodedPassword = passwordEncoder.encode(signUpDto.getPassWord());

            User user=User.builder().
                    userName(signUpDto.getUserName())
                    .passWord(encodedPassword)
                    .email(signUpDto.getEmail())
                    .roles(Arrays.asList("USER"))
                    .build();

            userRepository.save(user);


        }catch (Exception e){
            throw new ResourceNotFoundException("Failed To Register User"+e.getMessage());
        }

    }


    public LoginResponseDto Login(LoginDto loginDto){

        try {


            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDto.getUserName(), loginDto.getPassWord()));

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = userRepository.findByUserName(userDetails.getUsername()).orElseThrow();
            String token = authUtil.generateAccessToken(user);

            return new LoginResponseDto(token, user.getUserName());
        }
        catch (Exception e){
            e.printStackTrace();
            throw e;
        }



    }


}
