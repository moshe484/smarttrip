
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.EventTask;
import com.smarttrip.smarttrip.enums.TaskPriority;
import com.smarttrip.smarttrip.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventTaskRepository
        extends JpaRepository<EventTask, Long> {

    Optional<EventTask> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<EventTask>
    findBySchool_IdAndEvent_IdOrderByDueAtAsc(
            Long schoolId,
            Long eventId
    );

    List<EventTask>
    findBySchool_IdAndAssignedTo_IdOrderByDueAtAsc(
            Long schoolId,
            Long userId
    );

    List<EventTask>
    findBySchool_IdAndStatusOrderByDueAtAsc(
            Long schoolId,
            TaskStatus status
    );

    List<EventTask>
    findBySchool_IdAndPriorityOrderByDueAtAsc(
            Long schoolId,
            TaskPriority priority
    );

    long countBySchool_IdAndEvent_Id(
            Long schoolId,
            Long eventId
    );

    long countBySchool_IdAndEvent_IdAndStatus(
            Long schoolId,
            Long eventId,
            TaskStatus status
    );

    long countBySchool_IdAndStatus(
            Long schoolId,
            TaskStatus status
    );

    @Query("""
        SELECT t
        FROM EventTask t
        WHERE t.school.id = :schoolId
          AND t.status IN :statuses
          AND t.dueAt < :now
        ORDER BY t.dueAt ASC
        """)
    List<EventTask> findOverdueTasks(
            @Param("schoolId") Long schoolId,
            @Param("statuses") List<TaskStatus> statuses,
            @Param("now") LocalDateTime now
    );

    @Query("""
        SELECT t
        FROM EventTask t
        WHERE t.school.id = :schoolId
          AND t.status IN :statuses
          AND t.reminderAt <= :now
        ORDER BY t.reminderAt ASC
        """)
    List<EventTask> findTasksForReminder(
            @Param("schoolId") Long schoolId,
            @Param("statuses") List<TaskStatus> statuses,
            @Param("now") LocalDateTime now
    );

    @Query("""
        SELECT t
        FROM EventTask t
        WHERE t.school.id = :schoolId
          AND t.assignedTo.id = :userId
          AND t.status IN :statuses
        ORDER BY t.dueAt ASC
        """)
    List<EventTask> findOpenTasksByUser(
            @Param("schoolId") Long schoolId,
            @Param("userId") Long userId,
            @Param("statuses") List<TaskStatus> statuses
    );
}
