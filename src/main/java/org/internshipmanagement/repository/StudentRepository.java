package org.internshipmanagement.repository;

import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.StudentClass;
import org.internshipmanagement.model.User;
import org.internshipmanagement.model.Lecturer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);
    Optional<Student> findByStudentCode(String studentCode);
    boolean existsByStudentCode(String studentCode);
    
    @Query("SELECT s FROM Student s WHERE s.lecturer = :lecturer " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.className) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Student> findByLecturerWithFilter(
        @Param("lecturer") Lecturer lecturer,
        @Param("keyword") String keyword,
        Pageable pageable);
    
    @Query("SELECT s FROM Student s WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.className) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Student> findAllWithFilter(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT DISTINCT s FROM Student s LEFT JOIN FETCH s.user WHERE s.lecturer = :lecturer")
    List<Student> findByLecturerWithUser(@Param("lecturer") Lecturer lecturer);
    
    // Methods for StudentClass relationship
    List<Student> findByStudentClass(StudentClass studentClass);
    
    @Query("SELECT s FROM Student s WHERE s.studentClass = :studentClass " +
           "ORDER BY s.studentCode ASC")
    List<Student> findByStudentClassOrderByStudentCode(@Param("studentClass") StudentClass studentClass);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.studentClass = :studentClass")
    Long countByStudentClass(@Param("studentClass") StudentClass studentClass);
}

