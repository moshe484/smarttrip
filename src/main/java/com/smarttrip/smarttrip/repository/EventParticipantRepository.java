
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.EventParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventParticipantRepository
        extends JpaRepository<EventParticipant, Long> {

    Optional<EventParticipant> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<EventParticipant>
    findBySchool_IdAndEvent_IdOrderByIdAsc(
            Long schoolId,
            Long eventId
    );

    List<EventParticipant>
    findBySchool_IdAndClassRoom_Id(
            Long schoolId,
            Long classRoomId
    );

    boolean existsBySchool_IdAndEvent_IdAndClassRoom_Id(
            Long schoolId,
            Long eventId,
            Long classRoomId
    );

    long countBySchool_IdAndEvent_Id(
            Long schoolId,
            Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(p.plannedStudents), 0)
        FROM EventParticipant p
        WHERE p.school.id = :schoolId
          AND p.event.id = :eventId
        """)
    Long sumPlannedStudents(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(p.confirmedStudents), 0)
        FROM EventParticipant p
        WHERE p.school.id = :schoolId
          AND p.event.id = :eventId
        """)
    Long sumConfirmedStudents(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(p.teacherCount), 0)
        FROM EventParticipant p
        WHERE p.school.id = :schoolId
          AND p.event.id = :eventId
        """)
    Long sumTeachers(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(p.parentEscortCount), 0)
        FROM EventParticipant p
        WHERE p.school.id = :schoolId
          AND p.event.id = :eventId
        """)
    Long sumParentEscorts(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(
            SUM(
                p.confirmedStudents
                + p.teacherCount
                + p.parentEscortCount
            ), 0
        )
        FROM EventParticipant p
        WHERE p.school.id = :schoolId
          AND p.event.id = :eventId
        """)
    Long sumTotalParticipants(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );
}
