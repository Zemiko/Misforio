package com.misforio.model;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "project_invitation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectInvitation
{
    @Id
    @GeneratedValue
    private Long id;
    @Column
    private String email;
    @ManyToOne
    private Project project;
    @Enumerated(EnumType.STRING)
    private InvitationStatus status;
}
