package com.misforio.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_title", nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column
    private String url;

    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;

    @Column(nullable = false)
    private int maxSlots;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime deadline;

    //relacje
    @ManyToOne
    @JoinColumn(name="created_by",nullable = false)
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "project_id", nullable = false)
    @JsonIgnore
    private Project project;
    @ManyToOne
    @JoinColumn(name="manager_id")
    private User manager;

    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "task_users",
            joinColumns = @JoinColumn(name="task_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> assignedUsers = new ArrayList<>();
    @OneToMany(mappedBy = "task")
    @JsonIgnore
    private List<TaskAssignmentRequest> requests;
}
