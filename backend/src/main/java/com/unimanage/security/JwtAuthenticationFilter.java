package com.unimanage.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UserDetailsServiceImpl users;
    public JwtAuthenticationFilter(JwtService jwt, UserDetailsServiceImpl users){this.jwt=jwt;this.users=users;}
    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException{
        String header=request.getHeader("Authorization");
        if(header != null && header.startsWith("Bearer ")){
            try{
                String token=header.substring(7);
                String username=jwt.parse(token).getPayload().getSubject();
                var user=users.loadUserByUsername(username);
                if(!user.isEnabled() || !user.isAccountNonLocked()){
                    SecurityContextHolder.clearContext();
                    response.sendError(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED, "Account is disabled or locked");
                    return;
                }
                var auth=new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }catch(Exception ignored){
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request,response);
    }
}
