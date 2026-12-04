
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.GradeLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeLevelRepository
        extends JpaRepository<GradeLevel, Long> {

    Optional<GradeLevel> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<GradeLevel>
    findBySchool_IdOrderByGradeNumberAsc(
            Long schoolId
    );

    List<GradeLevel>
    findBySchool_IdAndActiveTrueOrderByGradeNumberAsc(
            Long schoolId
    );

    Optional<GradeLevel> findBySchool_IdAndGradeNumber(
            Long schoolId,
            Integer gradeNumber
    );

    boolean existsBySchool_IdAndGradeNumber(
            Long schoolId,
            Integer gradeNumber
    );

    boolean existsBySchool_IdAndGradeNumberAndIdNot(
            Long schoolId,
            Integer gradeNumber,
            Long id
    );

    long countBySchool_Id(Long schoolId);
}
