package com.smarttrip.smarttrip.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "grade_levels",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"school_id", "grade_number"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class GradeLevel extends SchoolOwnedEntity {

    @Column(name = "grade_number", nullable = false)
    private Integer gradeNumber;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private boolean active = true;
}
