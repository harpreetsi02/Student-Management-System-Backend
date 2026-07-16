package com.coachingplatform.backend.repository;

import com.coachingplatform.backend.entity.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ModuleRepository extends JpaRepository<Module, String> {

    // Course ke modules order se
    List<Module> findByCourseIdOrderByOrderIndexAsc(String courseId);

    Optional<Module> findByIdAndCourseId(String id, String courseId);

    // Reorder ke liye — ek module ka order update karo
    @Modifying
    @Query("UPDATE Module m SET m.orderIndex = :orderIndex WHERE m.id = :id")
    void updateOrderIndex(@Param("id") String id,
                          @Param("orderIndex") int orderIndex);
}