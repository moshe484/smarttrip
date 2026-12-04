
package com.smarttrip.smarttrip.repository;

import com.smarttrip.smarttrip.entity.AppUser;
import com.smarttrip.smarttrip.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AppUserRepository
        extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(
            String username,
            Long id
    );

    Optional<AppUser> findByIdAndSchool_Id(
            Long id,
            Long schoolId
    );

    List<AppUser> findBySchool_IdOrderByFullNameAsc(
            Long schoolId
    );

    List<AppUser>
    findBySchool_IdAndEnabledTrueOrderByFullNameAsc(
            Long schoolId
    );

    List<AppUser>
    findBySchool_IdAndRoleOrderByFullNameAsc(
            Long schoolId,
            Role role
    );

    List<AppUser> findByRoleAndSchoolIsNull(
            Role role
    );

    long countBySchool_Id(Long schoolId);

    long countBySchool_IdAndEnabledTrue(
            Long schoolId
    );

    long countBySchool_IdAndRole(
            Long schoolId,
            Role role
    );

    @Query("""
        SELECT u
        FROM AppUser u
        LEFT JOIN FETCH u.school
        WHERE u.username = :username
        """)
    Optional<AppUser> findByUsernameWithSchool(
            @Param("username") String username
    );

    @Query("""
        SELECT u
        FROM AppUser u
        WHERE u.school.id = :schoolId
          AND (
            LOWER(u.fullName) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.username) LIKE
                LOWER(CONCAT('%', :keyword, '%'))
          )
        """)
    Page<AppUser> searchUsers(
            @Param("schoolId") Long schoolId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
