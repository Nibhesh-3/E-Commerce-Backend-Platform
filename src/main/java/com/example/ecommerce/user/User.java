package com.example.ecommerce.user;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false, length = 190) private String email;
    @Column(nullable = false) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Role role = Role.USER;
    @Column(nullable = false, updatable = false) private Instant createdAt = Instant.now();
    protected User() {}
    public User(String name, String email, String password, Role role) { this.name=name; this.email=email; this.password=password; this.role=role; }
    public Long getId(){return id;} public String getName(){return name;} public String getEmail(){return email;}
    public String getPassword(){return password;} public Role getRole(){return role;} public Instant getCreatedAt(){return createdAt;}
}
