package com.smarttrip.smarttrip.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "event_buses",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"event_id", "bus_number"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class EventBus extends SchoolOwnedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private SchoolEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Column(name = "bus_number", nullable = false)
    private Integer busNumber;

    @Column(length = 30)
    private String vehicleNumber;

    @Column(nullable = false)
    private Integer capacity = 55;

    @Column(nullable = false)
    private Integer assignedPassengers = 0;

    @Column(length = 150)
    private String driverName;

    @Column(length = 30)
    private String driverPhone;

    @Column(length = 150)
    private String responsibleTeacher;

    private LocalDateTime departureAt;

    private LocalDateTime returnAt;

    @Column(length = 250)
    private String pickupLocation;

    @Column(nullable = false)
    private boolean confirmed = false;

    @Column(length = 1000)
    private String notes;

    @Transient
    public int getAvailableSeats() {
        return capacity - assignedPassengers;
    }
}
