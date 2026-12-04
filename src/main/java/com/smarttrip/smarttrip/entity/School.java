package com.smarttrip.smarttrip.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "schools")
@Getter
@Setter
@NoArgsConstructor
public class School extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String schoolCode;

    @Column(length = 100)
    private String city;

    @Column(length = 250)
    private String address;

    @Column(length = 30)
    private String phone;

    @Column(length = 150)
    private String email;

    @Column(length = 150)
    private String principalName;

    @Column(length = 500)
    private String logoStorageKey;

    @Column(nullable = false)
    private boolean active = true;
}
