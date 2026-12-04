
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.PriceQuote;
import com.smarttrip.smarttrip.enums.QuoteStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceQuoteRepository
        extends JpaRepository<PriceQuote, Long> {

    Optional<PriceQuote> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<PriceQuote>
    findBySchool_IdAndEvent_IdOrderByQuoteDateDesc(
            Long schoolId,
            Long eventId
    );

    List<PriceQuote>
    findBySchool_IdAndSupplier_IdOrderByQuoteDateDesc(
            Long schoolId,
            Long supplierId
    );

    List<PriceQuote>
    findBySchool_IdAndStatusOrderByQuoteDateDesc(
            Long schoolId,
            QuoteStatus status
    );

    List<PriceQuote>
    findBySchool_IdAndEvent_IdAndStatus(
            Long schoolId,
            Long eventId,
            QuoteStatus status
    );

    long countBySchool_IdAndStatus(
            Long schoolId,
            QuoteStatus status
    );

    long countBySchool_IdAndEvent_Id(
            Long schoolId,
            Long eventId
    );

    @Query("""
        SELECT q
        FROM PriceQuote q
        JOIN FETCH q.supplier
        WHERE q.school.id = :schoolId
          AND q.event.id = :eventId
          AND q.supplier.school.id = :schoolId
        ORDER BY q.amountBeforeVat *
            (1 + q.vatRate / 100.0) ASC
        """)
    List<PriceQuote> findQuotesForComparison(
            @Param("schoolId") Long schoolId,
            @Param("eventId") Long eventId
    );

    @Query("""
        SELECT q
        FROM PriceQuote q
        WHERE q.school.id = :schoolId
          AND q.validUntil IS NOT NULL
          AND q.validUntil < :today
          AND q.status IN :statuses
        """)
    List<PriceQuote> findExpiredQuotes(
            @Param("schoolId") Long schoolId,
            @Param("today") LocalDate today,
            @Param("statuses") List<QuoteStatus> statuses
    );
}
