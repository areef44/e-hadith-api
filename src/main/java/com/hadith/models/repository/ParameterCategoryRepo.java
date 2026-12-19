package com.hadith.models.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hadith.models.entities.ParameterCategory;

public interface ParameterCategoryRepo extends JpaRepository<ParameterCategory, Long> {
    boolean existsByCodeAndIsDeletedFalse(String code);

    boolean existsByNameAndIsDeletedFalse(String name);

    boolean existsByCodeAndIsDeletedFalseAndIdNot(String code, Long id);

    boolean existsByNameIgnoreCaseAndIsDeletedFalseAndIdNot(String name, Long id);

    Optional<ParameterCategory> findByIdAndIsDeletedFalse(Long Id);
    
    List<ParameterCategory> findByIsDeletedFalse();

    Page<ParameterCategory> findByNameContainsIgnoreCaseAndIsDeletedFalse(String name, Pageable pageable);

    @Query("""
            SELECT c FROM ParameterCategory c
            WHERE c.isDeleted = false
                AND (:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')))
                AND (:isActive IS NULL OR c.isActive = :isActive)
            """)
    Page<ParameterCategory> findByFilter(@Param("name") String name, @Param("isActive") Boolean isActive, Pageable pageable);
}
