package com.example.Recipe_Pal.SecurityConfig;


import com.example.Recipe_Pal.Entity.User;
import com.example.Recipe_Pal.Repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    private final AuthUtil authUtil;

    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
try {


    log.info("information request: {}", request.getRequestURI());

    final String requestTokenHolder = request.getHeader("Authorization");

    if (requestTokenHolder == null || !requestTokenHolder.startsWith("Bearer ")) {
        filterChain.doFilter(request, response);
        return;
    }
    String token = requestTokenHolder.substring(7).trim();
    // log.info("JWT received: {}", token);


    String username = authUtil.getUserNameFromToken(token);

    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

        User user = userRepository.findByUserName(username).orElseThrow();
        UsernamePasswordAuthenticationToken token1 = new UsernamePasswordAuthenticationToken(user, null, null);
        SecurityContextHolder.getContext().setAuthentication(token1);
    }
    filterChain.doFilter(request, response);
}
catch (Exception e){

    handlerExceptionResolver.resolveException(request,response,null,e);
}
    }
}
