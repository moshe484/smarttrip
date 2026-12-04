
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.School;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolRepository
        extends JpaRepository<School, Long> {

    Optional<School> findBySchoolCode(String schoolCode);

    boolean existsBySchoolCode(String schoolCode);

    boolean existsBySchoolCodeAndIdNot(
            String schoolCode,
            Long id
    );

    List<School> findAllByOrderByNameAsc();

    List<School> findByActiveTrueOrderByNameAsc();

    List<School> findByActiveFalseOrderByNameAsc();

    Page<School> findByNameContainingIgnoreCase(
            String name,
            Pageable pageable
    );

    Page<School> findByActive(
            boolean active,
            Pageable pageable
    );

    long countByActiveTrue();

    long countByActiveFalse();
}
