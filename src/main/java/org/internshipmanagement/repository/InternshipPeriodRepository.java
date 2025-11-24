package org.internshipmanagement.repository;

import org.internshipmanagement.model.Company;
import org.internshipmanagement.model.InternshipPeriod;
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
public interface InternshipPeriodRepository extends JpaRepository<InternshipPeriod, Long> {
    Optional<InternshipPeriod> findByActiveTrue();
    List<InternshipPeriod> findByActiveTrueOrderByStartDateDesc();
    
    @Query("SELECT p FROM InternshipPeriod p WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:active IS NULL OR p.active = :active) " +
           "AND (:lecturerId IS NULL OR p.lecturer.id = :lecturerId)")
    Page<InternshipPeriod> findAllWithFilter(
        @Param("keyword") String keyword,
        @Param("active") Boolean active,
        @Param("lecturerId") Long lecturerId,
        Pageable pageable);
    
    List<InternshipPeriod> findByLecturer(Lecturer lecturer);
    
    @Query("SELECT DISTINCT p FROM InternshipPeriod p LEFT JOIN FETCH p.lecturer l WHERE l = :lecturer")
    List<InternshipPeriod> findByLecturerWithJoins(@Param("lecturer") Lecturer lecturer);
    
    @Query("SELECT p FROM InternshipPeriod p LEFT JOIN FETCH p.lecturer WHERE p.id = :id")
    Optional<InternshipPeriod> findByIdWithLecturer(@Param("id") Long id);
    
    @Query("SELECT DISTINCT p FROM InternshipRegistration r " +
           "JOIN r.period p " +
           "LEFT JOIN FETCH p.lecturer l " +
           "WHERE r.company = :company " +
           "ORDER BY p.startDate DESC")
    List<InternshipPeriod> findByCompany(@Param("company") Company company);
    
    // Dashboard statistics
    long countByActiveTrue();
    
    // Search by name
    Page<InternshipPeriod> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
}
