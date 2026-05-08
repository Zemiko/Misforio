package com.misforio.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name= "user_project")
public class UserProject
{
    @EmbeddedId
    private UserProjectId id = new UserProjectId();
    @ManyToOne
    @MapsId("userId")
    @JsonIgnore
    private  User user;

    @ManyToOne
    @MapsId("projectId")
    @JsonIgnore
    private Project project;

    @Enumerated(EnumType.STRING)
    private Role role;
}
