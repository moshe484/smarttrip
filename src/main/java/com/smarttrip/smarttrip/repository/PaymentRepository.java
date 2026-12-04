
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<Payment>
    findBySchool_IdAndExpense_IdOrderByPaymentDateDesc(
            Long schoolId,
            Long expenseId
    );

    List<Payment>
    findBySchool_IdAndExpense_IdAndCancelledFalse(
            Long schoolId,
            Long expenseId
    );

    List<Payment>
    findBySchool_IdAndPaymentDateBetweenAndCancelledFalse(
            Long schoolId,
            LocalDate from,
            LocalDate to
    );

    long countBySchool_IdAndCancelledFalse(
            Long schoolId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.school.id = :schoolId
          AND p.expense.id = :expenseId
          AND p.expense.school.id = :schoolId
          AND p.cancelled = false
        """)
    BigDecimal sumPaidByExpense(
            @Param("schoolId") Long schoolId,
            @Param("expenseId") Long expenseId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.school.id = :schoolId
          AND p.expense.school.id = :schoolId
          AND p.expense.event.id = :eventId
          AND p.expense.cancelled = false
          AND p.expense.approved = true
          AND p.cancelled = false
        """)
    BigDecimal sumPaidByEvent(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.school.id = :schoolId
          AND p.expense.school.id = :schoolId
          AND p.expense.cancelled = false
          AND p.expense.approved = true
          AND p.cancelled = false
        """)
    BigDecimal sumPaidBySchool(
            @Param("schoolId") Long schoolId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.school.id = :schoolId
          AND p.expense.school.id = :schoolId
          AND p.expense.supplier.id = :supplierId
          AND p.cancelled = false
        """)
    BigDecimal sumPaidBySupplier(
            @Param("schoolId") Long schoolId,
            @Param("supplierId") Long supplierId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.school.id = :schoolId
          AND p.cancelled = false
          AND p.paymentDate BETWEEN :from AND :to
        """)
    BigDecimal sumPaymentsInRange(
            @Param("schoolId") Long schoolId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to
    );

    @Query("""
        SELECT p
        FROM Payment p
        JOIN FETCH p.expense e
        WHERE p.school.id = :schoolId
          AND e.school.id = :schoolId
          AND e.event.id = :eventId
        ORDER BY p.paymentDate DESC
        """)
    List<Payment> findPaymentsByEvent(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );
}
