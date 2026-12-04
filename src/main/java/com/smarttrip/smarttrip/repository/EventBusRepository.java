
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.EventBus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventBusRepository
        extends JpaRepository<EventBus, Long> {

    Optional<EventBus> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<EventBus>
    findBySchool_IdAndEvent_IdOrderByBusNumberAsc(
            Long schoolId,
            Long eventId
    );

    List<EventBus>
    findBySchool_IdAndEvent_IdAndConfirmedTrue(
            Long schoolId,
            Long eventId
    );

    List<EventBus>
    findBySchool_IdAndEvent_IdAndConfirmedFalse(
            Long schoolId,
            Long eventId
    );

    List<EventBus> findBySchool_IdAndSupplier_Id(
            Long schoolId,
            Long supplierId
    );

    boolean existsBySchool_IdAndEvent_IdAndBusNumber(
            Long schoolId,
            Long eventId,
            Integer busNumber
    );

    boolean existsBySchool_IdAndEvent_IdAndBusNumberAndIdNot(
            Long schoolId,
            Long eventId,
            Integer busNumber,
            Long id
    );

    long countBySchool_IdAndEvent_Id(
            Long schoolId,
            Long eventId
    );

    long countBySchool_IdAndEvent_IdAndConfirmedTrue(
            Long schoolId,
            Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(b.capacity), 0)
        FROM EventBus b
        WHERE b.school.id = :schoolId
          AND b.event.id = :eventId
        """)
    Long sumTotalCapacity(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(b.assignedPassengers), 0)
        FROM EventBus b
        WHERE b.school.id = :schoolId
          AND b.event.id = :eventId
        """)
    Long sumAssignedPassengers(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(
            SUM(b.capacity - b.assignedPassengers), 0
        )
        FROM EventBus b
        WHERE b.school.id = :schoolId
          AND b.event.id = :eventId
        """)
    Long sumAvailableSeats(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(b.capacity), 0)
        FROM EventBus b
        WHERE b.school.id = :schoolId
          AND b.event.id = :eventId
          AND b.confirmed = true
        """)
    Long sumConfirmedCapacity(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );
}
