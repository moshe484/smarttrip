package com.smarttrip.smarttrip.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "event_participants",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"event_id", "class_room_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class EventParticipant extends SchoolOwnedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private SchoolEvent event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_room_id", nullable = false)
    private ClassRoom classRoom;

    @Column(nullable = false)
    private Integer plannedStudents = 0;

    @Column(nullable = false)
    private Integer confirmedStudents = 0;

    @Column(nullable = false)
    private Integer teacherCount = 0;

    @Column(nullable = false)
    private Integer parentEscortCount = 0;

    @Column(length = 1000)
    private String notes;

    @Transient
    public int getTotalParticipants() {
        return confirmedStudents
                + teacherCount
                + parentEscortCount;
    }
}

