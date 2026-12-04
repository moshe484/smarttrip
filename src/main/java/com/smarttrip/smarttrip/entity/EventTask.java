package com.smarttrip.smarttrip.entity;

import com.smarttrip.smarttrip.enums.TaskPriority;
import com.smarttrip.smarttrip.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_tasks")
@Getter
@Setter
@NoArgsConstructor
public class EventTask extends SchoolOwnedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private SchoolEvent event;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to_id")
    private AppUser assignedTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskStatus status = TaskStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskPriority priority = TaskPriority.MEDIUM;

    private LocalDateTime dueAt;

    private LocalDateTime reminderAt;

    private LocalDateTime completedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
