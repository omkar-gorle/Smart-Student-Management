package com.unimanage.controller;

import com.unimanage.dto.AuthDtos.*;
import com.unimanage.entity.UserAccount;
import com.unimanage.exception.ApiException;
import com.unimanage.repository.UserAccountRepository;
import com.unimanage.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthenticationManager authManager;
    private final UserAccountRepository users;
    private final JwtService jwt;
    private final PasswordEncoder passwords;
    public AuthController(AuthenticationManager authManager,UserAccountRepository users,JwtService jwt,PasswordEncoder passwords){
        this.authManager=authManager;this.users=users;this.jwt=jwt;this.passwords=passwords;
    }
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){
        try{
            authManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(),request.password()));
        }catch(org.springframework.security.core.AuthenticationException ex){
            users.findByUsername(request.username()).or(() -> users.findByEmail(request.username())).ifPresent(u->{
                int attempts=u.getFailedAttempts()+1;
                u.setFailedAttempts(attempts);
                u.setAccountLocked(attempts>=5);
                users.save(u);
            });
            throw new ApiException(401,"Invalid username or password");
        }
        var u=users.findByUsername(request.username()).or(() -> users.findByEmail(request.username()))
            .orElseThrow(() -> new ApiException(401,"Invalid username or password"));
        if(!u.isEnabled() || u.isAccountLocked()) throw new ApiException(401,"Account is disabled");
        u.setFailedAttempts(0); users.save(u);
        return new LoginResponse(jwt.generate(u),3600000,new UserInfo(u.getId(),u.getUsername(),u.getEmail(),u.getRole()));
    }
    @GetMapping("/me")
    public UserInfo me(Authentication authentication){
        var u=users.findByUsername(authentication.getName()).orElseThrow();
        return new UserInfo(u.getId(),u.getUsername(),u.getEmail(),u.getRole());
    }
    @PostMapping("/logout")
    public java.util.Map<String,String> logout(){return java.util.Map.of("message","Logout successful");}
}
