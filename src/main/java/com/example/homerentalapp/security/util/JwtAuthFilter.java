package com.example.homerentalapp.security.util;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.homerentalapp.model.User;
import com.example.homerentalapp.repo.UserRepo;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepo userrepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String email = jwtUtil.extractEmail(token);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Optional<User> userOptional = userrepo.findByEmail(email);

                if (userOptional.isPresent() && jwtUtil.validateToken(token)) {
                    User user = userOptional.get();
                    
                    System.out.println("Setting auth for user: " + user.getEmail() + ", role: " + user.getRole());
                    
                    UsernamePasswordAuthenticationToken authToken =
                    	    new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    
                    SecurityContextHolder.getContext().setAuthentication(authToken);                 
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
