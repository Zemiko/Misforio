package com.misforio.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;

    @Column(nullable = true)
    private String firstName;

    @Column(nullable = true)
    private String lastName;

    @Column(nullable = true)
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    private Role role;
    //token i aktywacja
    @Column
    private boolean enabled;
    @Column(unique = true)
    private String token;
    @Column
    private LocalDateTime tokenExpiry;
    //token do resetowania hasła
    @Column
    private String resetPassToken;
    @Column
    private LocalDateTime resetPassTokenExpiry;

    @Column(nullable = false)
    @JsonIgnore
    @Builder.Default
    private boolean deleted = false;
    @Column
    private Long lastActivity;
    @Column
    private Long lastLogin;
    @Column
    private Boolean online =false;
    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private Set<UserProject> userProjects;
}