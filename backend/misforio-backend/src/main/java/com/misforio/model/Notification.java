package com.misforio.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notification")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification
{
    @Id
    @GeneratedValue
    private Long id;
    @Column
    private String message;
    @Enumerated(EnumType.STRING)
    private NotificationType type;
    @Column
    private  boolean read = false;
    @Column
    private  long relatedId;
    @Column
    private String relatedType;

    @ManyToOne
    private User user;
    private Long createdAt = System.currentTimeMillis();
}
