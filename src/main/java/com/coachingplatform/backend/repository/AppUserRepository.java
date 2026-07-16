package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.AppUser;
import com.coachingplatform.backend.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, String> {

    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT COUNT(u) FROM AppUser u WHERE u.coaching.id = :coachingId AND u.role = :role")
    long countByCoachingIdAndRole(@Param("coachingId") String coachingId,
                                  @Param("role") Role role);

    long countByRole(Role role);

    // Coaching ke saare students
    // List<AppUser> findByCoachingIdAndRole(String coachingId, Role role);
    @Query("SELECT u FROM AppUser u WHERE u.coaching.id = :coachingId AND u.role = :role")
    List<AppUser> findByCoachingIdAndRole(@Param("coachingId") String coachingId,
                                          @Param("role") Role role);

    // Search by name ya email
    @Query("""
    SELECT u FROM AppUser u
    WHERE u.coaching.id = :coachingId
    AND u.role = 'STUDENT'
    AND (LOWER(u.name) LIKE %:q% OR LOWER(u.email) LIKE %:q%)
    """)
    List<AppUser> searchStudents(@Param("coachingId") String coachingId,
                                 @Param("q") String q);

//   Search teachers
    @Query("SELECT u FROM AppUser u WHERE u.coaching.id = :coachingId " +
            "AND u.role = 'TEACHER' " +
            "AND (LOWER(u.name) LIKE %:q% OR LOWER(u.email) LIKE %:q%)")
    List<AppUser> searchTeachers(@Param("coachingId") String coachingId,
                                 @Param("q") String q);
}