
package com.smarttrip.smarttrip.entity;

import com.smarttrip.smarttrip.enums.LicenseStatus;
import com.smarttrip.smarttrip.enums.LicenseType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "school_licenses")
@Getter
@Setter
@NoArgsConstructor
public class SchoolLicense extends SchoolOwnedEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LicenseType licenseType = LicenseType.DEMO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LicenseStatus status = LicenseStatus.ACTIVE;

    @Column(nullable = false)
    private Instant startAt;

    @Column(nullable = false)
    private Instant endAt;

    @Column(nullable = false)
    private Integer maxUsers = 10;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyPrice = BigDecimal.ZERO;

    @Column(length = 1000)
    private String notes;

    public boolean isValid() {

        Instant now = Instant.now();

        return status == LicenseStatus.ACTIVE
                && startAt != null
                && endAt != null
                && !now.isBefore(startAt)
                && now.isBefore(endAt);
    }
}
