package com.example.ecommerce.security;

import com.example.ecommerce.user.User;
import com.example.ecommerce.user.UserRepository;
import java.util.Collections;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository users;
    public UserDetailsServiceImpl(UserRepository users){this.users=users;}
    @Override public UserDetails loadUserByUsername(String email){
        User user=users.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("User not found"));
        return new org.springframework.security.core.userdetails.User(user.getEmail(),user.getPassword(),
                Collections.singleton(new SimpleGrantedAuthority("ROLE_"+user.getRole().name())));
    }
}
