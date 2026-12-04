
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.ClassRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRoomRepository
        extends JpaRepository<ClassRoom, Long> {

    Optional<ClassRoom> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<ClassRoom> findBySchool_IdOrderByNameAsc(
            Long schoolId
    );

    List<ClassRoom>
    findBySchool_IdAndGradeLevel_IdOrderByClassNumberAsc(
            Long schoolId,
            Long gradeId
    );

    List<ClassRoom>
    findBySchool_IdAndGradeLevel_IdAndActiveTrueOrderByClassNumberAsc(
            Long schoolId,
            Long gradeId
    );

    boolean existsBySchool_IdAndGradeLevel_IdAndClassNumber(
            Long schoolId,
            Long gradeId,
            Integer classNumber
    );

    boolean existsBySchool_IdAndGradeLevel_IdAndClassNumberAndIdNot(
            Long schoolId,
            Long gradeId,
            Integer classNumber,
            Long id
    );

    long countBySchool_Id(Long schoolId);

    long countBySchool_IdAndGradeLevel_Id(
            Long schoolId,
            Long gradeId
    );

    @Query("""
        SELECT COALESCE(SUM(c.studentCount), 0)
        FROM ClassRoom c
        WHERE c.school.id = :schoolId
          AND c.active = true
        """)
    Long sumStudentsBySchool(
            @Param("schoolId") Long schoolId
    );

    @Query("""
        SELECT COALESCE(SUM(c.studentCount), 0)
        FROM ClassRoom c
        WHERE c.school.id = :schoolId
          AND c.gradeLevel.id = :gradeId
          AND c.active = true
        """)
    Long sumStudentsByGrade(
            @Param("schoolId") Long schoolId,
            @Param("gradeId") Long gradeId
    );

    @Query("""
        SELECT c
        FROM ClassRoom c
        JOIN FETCH c.gradeLevel
        WHERE c.school.id = :schoolId
        ORDER BY c.gradeLevel.gradeNumber,
                 c.classNumber
        """)
    List<ClassRoom> findAllWithGradeBySchool(
            @Param("schoolId") Long schoolId
    );
}
