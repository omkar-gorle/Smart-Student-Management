package com.unimanage.security;

import com.unimanage.repository.UserAccountRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserAccountRepository users;
    public UserDetailsServiceImpl(UserAccountRepository users){this.users=users;}
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var u=users.findByUsername(username).or(() -> users.findByEmail(username))
            .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
        return org.springframework.security.core.userdetails.User
            .withUsername(u.getUsername()).password(u.getPasswordHash())
            .authorities(new SimpleGrantedAuthority("ROLE_"+u.getRole().name()))
            .accountLocked(u.isAccountLocked()).disabled(!u.isEnabled()).build();
    }
}
