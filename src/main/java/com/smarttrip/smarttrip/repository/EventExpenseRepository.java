
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.EventExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventExpenseRepository
        extends JpaRepository<EventExpense, Long> {

    Optional<EventExpense> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<EventExpense>
    findBySchool_IdAndEvent_IdOrderByExpenseDateDesc(
            Long schoolId,
            Long eventId
    );

    List<EventExpense>
    findBySchool_IdAndSupplier_IdOrderByExpenseDateDesc(
            Long schoolId,
            Long supplierId
    );

    List<EventExpense>
    findBySchool_IdAndEvent_IdAndCancelledFalse(
            Long schoolId,
            Long eventId
    );

    List<EventExpense>
    findBySchool_IdAndApprovedFalseAndCancelledFalse(
            Long schoolId
    );

    boolean existsBySchool_IdAndQuote_Id(
            Long schoolId,
            Long quoteId
    );

    long countBySchool_IdAndApprovedFalseAndCancelledFalse(
            Long schoolId
    );

    @Query("""
        SELECT COALESCE(SUM(e.totalAmount), 0)
        FROM EventExpense e
        WHERE e.school.id = :schoolId
          AND e.event.id = :eventId
          AND e.cancelled = false
        """)
    BigDecimal sumEventExpenses(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(e.totalAmount), 0)
        FROM EventExpense e
        WHERE e.school.id = :schoolId
          AND e.event.id = :eventId
          AND e.approved = true
          AND e.cancelled = false
        """)
    BigDecimal sumApprovedEventExpenses(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(e.totalAmount), 0)
        FROM EventExpense e
        WHERE e.school.id = :schoolId
          AND e.approved = true
          AND e.cancelled = false
        """)
    BigDecimal sumSchoolApprovedExpenses(
            @Param("schoolId") Long schoolId
    );

    @Query("""
        SELECT e
        FROM EventExpense e
        WHERE e.school.id = :schoolId
          AND e.approved = true
          AND e.cancelled = false
          AND e.dueDate < :today
          AND e.totalAmount > (
              SELECT COALESCE(SUM(p.amount), 0)
              FROM Payment p
              WHERE p.expense = e
                AND p.school.id = :schoolId
                AND p.cancelled = false
          )
        ORDER BY e.dueDate ASC
        """)
    List<EventExpense> findOverdueExpenses(
            @Param("schoolId") Long schoolId,
            @Param("today") LocalDate today
    );

    @Query("""
        SELECT e
        FROM EventExpense e
        WHERE e.school.id = :schoolId
          AND e.approved = true
          AND e.cancelled = false
          AND e.dueDate BETWEEN :from AND :to
          AND e.totalAmount > (
              SELECT COALESCE(SUM(p.amount), 0)
              FROM Payment p
              WHERE p.expense = e
                AND p.school.id = :schoolId
                AND p.cancelled = false
          )
        ORDER BY e.dueDate ASC
        """)
    List<EventExpense> findUpcomingExpenses(
            @Param("schoolId") Long schoolId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );
}
