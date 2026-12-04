
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.Supplier;
import com.smarttrip.smarttrip.enums.SupplierType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository
        extends JpaRepository<Supplier, Long> {

    Optional<Supplier> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<Supplier>
    findBySchool_IdOrderByCompanyNameAsc(
            Long schoolId
    );

    List<Supplier>
    findBySchool_IdAndActiveTrueOrderByCompanyNameAsc(
            Long schoolId
    );

    List<Supplier>
    findBySchool_IdAndSupplierTypeAndActiveTrueOrderByCompanyNameAsc(
            Long schoolId,
            SupplierType supplierType
    );

    Page<Supplier> findBySchool_Id(
            Long schoolId,
            Pageable pageable
    );

    boolean existsBySchool_IdAndBusinessNumber(
            Long schoolId,
            String businessNumber
    );

    boolean existsBySchool_IdAndBusinessNumberAndIdNot(
            Long schoolId,
            String businessNumber,
            Long id
    );

    long countBySchool_Id(Long schoolId);

    long countBySchool_IdAndActiveTrue(
            Long schoolId
    );

    @Query("""
        SELECT s
        FROM Supplier s
        WHERE s.school.id = :schoolId
          AND (
            LOWER(s.companyName) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(COALESCE(s.contactName, '')) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
            OR COALESCE(s.phone, '') LIKE
                CONCAT('%', :keyword, '%')
          )
        """)
    Page<Supplier> searchSuppliers(
            @Param("schoolId") Long schoolId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
