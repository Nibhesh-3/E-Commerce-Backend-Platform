package com.example.ecommerce.auth;

import com.example.ecommerce.security.JwtService;
import com.example.ecommerce.user.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users; private final PasswordEncoder encoder; private final AuthenticationManager auth; private final JwtService jwt;
    public AuthController(UserRepository users,PasswordEncoder encoder,AuthenticationManager auth,JwtService jwt){this.users=users;this.encoder=encoder;this.auth=auth;this.jwt=jwt;}
    public record RegisterRequest(@NotBlank @Size(max=100) String name,@Email @NotBlank @Size(max=190) String email,@NotBlank @Size(min=8,max=72) String password){}
    public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
    public record TokenResponse(String token,String tokenType,String email,String role){}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse register(@Valid @RequestBody RegisterRequest request){
        String email=request.email().trim().toLowerCase();if(users.existsByEmail(email))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
        User user=users.save(new User(request.name().trim(),email,encoder.encode(request.password()),Role.USER));
        return new TokenResponse(jwt.generate(user.getEmail()),"Bearer",user.getEmail(),user.getRole().name());
    }
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request){
        String email=request.email().trim().toLowerCase();auth.authenticate(new UsernamePasswordAuthenticationToken(email,request.password()));
        User user=users.findByEmail(email).orElseThrow();return new TokenResponse(jwt.generate(email),"Bearer",email,user.getRole().name());
    }
}
