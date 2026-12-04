
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.SchoolEvent;
import com.smarttrip.smarttrip.enums.EventStatus;
import com.smarttrip.smarttrip.enums.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolEventRepository
        extends JpaRepository<SchoolEvent, Long> {

    Optional<SchoolEvent> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<SchoolEvent>
    findBySchool_IdOrderByStartAtAsc(
            Long schoolId
    );

    Page<SchoolEvent> findBySchool_Id(
            Long schoolId,
            Pageable pageable
    );

    List<SchoolEvent>
    findBySchool_IdAndEventTypeOrderByStartAtAsc(
            Long schoolId,
            EventType eventType
    );

    List<SchoolEvent>
    findBySchool_IdAndStatusOrderByStartAtAsc(
            Long schoolId,
            EventStatus status
    );

    List<SchoolEvent>
    findBySchool_IdAndCoordinator_IdOrderByStartAtAsc(
            Long schoolId,
            Long coordinatorId
    );

    List<SchoolEvent>
    findBySchool_IdAndStartAtGreaterThanEqualOrderByStartAtAsc(
            Long schoolId,
            LocalDateTime now
    );

    long countBySchool_Id(Long schoolId);

    long countBySchool_IdAndStatus(
            Long schoolId,
            EventStatus status
    );

    long countBySchool_IdAndEventType(
            Long schoolId,
            EventType eventType
    );

    @Query("""
        SELECT e
        FROM SchoolEvent e
        WHERE e.school.id = :schoolId
          AND e.startAt < :end
          AND e.endAt > :start
        ORDER BY e.startAt ASC
        """)
    List<SchoolEvent> findEventsInRange(
            @Param("schoolId") Long schoolId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
        SELECT e
        FROM SchoolEvent e
        WHERE e.school.id = :schoolId
          AND e.endAt >= :now
          AND e.status <> :excludedStatus
        ORDER BY e.startAt ASC
        """)
    List<SchoolEvent> findUpcomingEvents(
            @Param("schoolId") Long schoolId,
            @Param("now") LocalDateTime now,
            @Param("excludedStatus") EventStatus excludedStatus,
            Pageable pageable
    );

    @Query("""
        SELECT e
        FROM SchoolEvent e
        WHERE e.school.id = :schoolId
          AND (
            LOWER(e.title) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(COALESCE(e.destination, '')) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
          )
        """)
    Page<SchoolEvent> searchEvents(
            @Param("schoolId") Long schoolId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
        SELECT DISTINCT p.event
        FROM EventParticipant p
        WHERE p.school.id = :schoolId
          AND p.event.school.id = :schoolId
          AND p.classRoom.school.id = :schoolId
          AND p.classRoom.gradeLevel.id = :gradeId
        ORDER BY p.event.startAt ASC
        """)
    List<SchoolEvent> findEventsByGrade(
            @Param("schoolId") Long schoolId,
            @Param("gradeId") Long gradeId
    );

    @Query("""
        SELECT COALESCE(SUM(e.approvedBudget), 0)
        FROM SchoolEvent e
        WHERE e.school.id = :schoolId
          AND e.status <> :excludedStatus
        """)
    BigDecimal sumApprovedBudgets(
            @Param("schoolId") Long schoolId,
            @Param("excludedStatus") EventStatus excludedStatus
    );
}
