package com.smarttrip.smarttrip.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "class_rooms",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"grade_level_id", "class_number"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class ClassRoom extends SchoolOwnedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grade_level_id", nullable = false)
    private GradeLevel gradeLevel;

    @Column(name = "class_number", nullable = false)
    private Integer classNumber;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 150)
    private String teacherName;

    @Column(nullable = false)
    private Integer studentCount = 0;

    @Column(nullable = false)
    private boolean active = true;
}
