package org.internshipmanagement.repository;

import org.internshipmanagement.model.StudentClass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentClassRepository extends JpaRepository<StudentClass, Long> {
    
    Optional<StudentClass> findByClassCode(String classCode);
    
    boolean existsByClassCode(String classCode);
    
    List<StudentClass> findByIsActiveTrue();
    
    @Query("SELECT sc FROM StudentClass sc WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(sc.classCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(sc.className) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(sc.major) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<StudentClass> searchClasses(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT sc FROM StudentClass sc WHERE " +
           "sc.isActive = :isActive AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(sc.classCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(sc.className) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<StudentClass> searchClassesByStatus(@Param("isActive") Boolean isActive, 
                                             @Param("keyword") String keyword, 
                                             Pageable pageable);
    
    List<StudentClass> findByDepartment(String department);
    
    List<StudentClass> findByMajor(String major);
    
    @Query("SELECT sc FROM StudentClass sc WHERE sc.classAdvisor.id = :lecturerId")
    List<StudentClass> findByClassAdvisorId(@Param("lecturerId") Long lecturerId);
}
