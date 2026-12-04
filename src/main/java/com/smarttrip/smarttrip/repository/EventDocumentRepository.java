
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.EventDocument;
import com.smarttrip.smarttrip.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EventDocumentRepository
        extends JpaRepository<EventDocument, Long> {

    Optional<EventDocument> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    Optional<EventDocument> findByStorageKeyAndSchool_Id(
            String storageKey,
            Long schoolId
    );

    boolean existsByStorageKey(String storageKey);

    List<EventDocument>
    findBySchool_IdAndEvent_IdOrderByCreatedAtDesc(
            Long schoolId,
            Long eventId
    );

    List<EventDocument>
    findBySchool_IdAndEvent_IdAndDocumentType(
            Long schoolId,
            Long eventId,
            DocumentType documentType
    );

    List<EventDocument> findBySchool_IdAndQuote_Id(
            Long schoolId,
            Long quoteId
    );

    List<EventDocument> findBySchool_IdAndExpense_Id(
            Long schoolId,
            Long expenseId
    );

    List<EventDocument> findBySchool_IdAndPayment_Id(
            Long schoolId,
            Long paymentId
    );

    long countBySchool_Id(Long schoolId);

    long countBySchool_IdAndEvent_Id(
            Long schoolId,
            Long eventId
    );

    boolean existsBySchool_IdAndEvent_IdAndDocumentType(
            Long schoolId,
            Long eventId,
            DocumentType documentType
    );

    @Query("""
        SELECT COALESCE(SUM(d.fileSize), 0)
        FROM EventDocument d
        WHERE d.school.id = :schoolId
        """)
    Long sumStorageUsage(
            @Param("schoolId") Long schoolId
    );

    @Query("""
        SELECT d
        FROM EventDocument d
        WHERE d.school.id = :schoolId
          AND (
            LOWER(d.title) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(d.originalFileName) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
          )
        ORDER BY d.createdAt DESC
        """)
    List<EventDocument> searchDocuments(
            @Param("schoolId") Long schoolId,
            @Param("keyword") String keyword
    );
}
