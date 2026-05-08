package com.misforio.config;

import com.misforio.model.User;
import com.misforio.repository.URepository;
import com.misforio.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final URepository  uRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
        throws ServletException, IOException
    {
        String path = request.getServletPath();
        if(path.startsWith("/api/auth"))
        {
            filterChain.doFilter(request,response);
            return;
        }
        final String authHeader = request.getHeader("Authorization");

        if(authHeader ==null || !authHeader.startsWith("Bearer "))
        {
            filterChain.doFilter(request, response);
            return;
        }
        try{
            String token = authHeader.substring( 7);
            String email = jwtService.extractEmail(token);
            User user = uRepository.findByEmailAndDeletedFalse(email)
                    .orElseThrow(() -> new RuntimeException("USER NOT FOUND IN FILTER: " + email));
            if(user != null)
            {
                user.setLastActivity(System.currentTimeMillis());
                user.setLastLogin(System.currentTimeMillis());
                user.setOnline(true);
                uRepository.save(user);
                UsernamePasswordAuthenticationToken authtoken = new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" +user.getRole().name()))
                );
                SecurityContextHolder.getContext().setAuthentication(authtoken);
            }
            filterChain.doFilter(request,response);
        }catch (Exception e)
        {
            e.printStackTrace();
            filterChain.doFilter(request, response);

            return;
        }
    }
}
