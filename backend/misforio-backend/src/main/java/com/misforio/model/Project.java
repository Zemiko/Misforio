package com.misforio.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.*;
@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;
    @Column(unique = true)
    private String inviteCode;

    @Column(nullable = false)
    @JsonIgnore
    @Builder.Default
    private boolean deleted = false;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<Task> tasks = new HashSet<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<UserProject> userProjects = new HashSet<>();
    public Set<User> getMembers()
    {
        if(userProjects == null)
            return new HashSet<>();

        return userProjects.stream()
                .map(UserProject::getUser)
                .collect(Collectors.toSet());
    }

}
