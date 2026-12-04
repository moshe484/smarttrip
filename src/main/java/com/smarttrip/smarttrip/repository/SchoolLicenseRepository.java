
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.SchoolLicense;
import com.smarttrip.smarttrip.enums.LicenseStatus;
import com.smarttrip.smarttrip.enums.LicenseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolLicenseRepository
        extends JpaRepository<SchoolLicense, Long> {

    Optional<SchoolLicense> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<SchoolLicense>
    findBySchool_IdOrderByStartAtDesc(Long schoolId);

    List<SchoolLicense> findByStatus(
            LicenseStatus status
    );

    List<SchoolLicense> findByLicenseType(
            LicenseType licenseType
    );

    Optional<SchoolLicense>
    findFirstBySchool_IdOrderByStartAtDesc(Long schoolId);

    @Query("""
        SELECT l
        FROM SchoolLicense l
        WHERE l.school.id = :schoolId
          AND l.status = :status
          AND l.startAt <= :now
          AND l.endAt > :now
        ORDER BY l.endAt DESC
        """)
    List<SchoolLicense> findValidLicenses(
            @Param("schoolId") Long schoolId,
            @Param("status") LicenseStatus status,
            @Param("now") Instant now
    );

    @Query("""
        SELECT l
        FROM SchoolLicense l
        WHERE l.status = :status
          AND l.endAt <= :now
        """)
    List<SchoolLicense> findExpiredLicenses(
            @Param("status") LicenseStatus status,
            @Param("now") Instant now
    );

    List<SchoolLicense> findByStatusAndEndAtBetween(
            LicenseStatus status,
            Instant from,
            Instant to
    );

    long countByLicenseTypeAndStatus(
            LicenseType licenseType,
            LicenseStatus status
    );
}
