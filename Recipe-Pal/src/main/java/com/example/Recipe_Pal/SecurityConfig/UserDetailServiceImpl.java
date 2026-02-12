package com.example.Recipe_Pal.SecurityConfig;


import com.example.Recipe_Pal.Entity.User;
import com.example.Recipe_Pal.Exceptions.ResourceNotFoundException;
import com.example.Recipe_Pal.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserDetailServiceImpl implements UserDetailsService {



    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException{

        com.example.Recipe_Pal.Entity.User user = userRepository.findByUserName(userName).orElseThrow(() -> new ResourceNotFoundException("User not Found"));
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUserName())
                .password(user.getPassWord())
                .roles(user.getRoles().toArray(new String[0]))
                .build();

    }

}
