package org.internshipmanagement.repository;

import org.internshipmanagement.model.Evaluation;
import org.internshipmanagement.model.Evaluation.EvaluatorType;
import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.InternshipRegistration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {
    List<Evaluation> findByStudent(Student student);
    List<Evaluation> findByRegistration(InternshipRegistration registration);
    Optional<Evaluation> findByStudentAndEvaluatorType(Student student, EvaluatorType evaluatorType);
    Optional<Evaluation> findByRegistrationAndEvaluatorType(InternshipRegistration registration, EvaluatorType evaluatorType);
    
    @Query("SELECT e FROM Evaluation e " +
           "LEFT JOIN FETCH e.student s " +
           "LEFT JOIN FETCH s.user " +
           "LEFT JOIN FETCH e.registration reg " +
           "LEFT JOIN FETCH reg.company " +
           "LEFT JOIN FETCH e.lecturer l " +
           "LEFT JOIN FETCH l.user " +
           "LEFT JOIN FETCH e.company " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(reg.company.name) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:periodId IS NULL OR reg.period.id = :periodId) " +
           "AND (:companyId IS NULL OR reg.company.id = :companyId) " +
           "AND (:evaluatorType IS NULL OR e.evaluatorType = :evaluatorType)")
    Page<Evaluation> findAllWithFilter(
        @Param("keyword") String keyword,
        @Param("periodId") Long periodId,
        @Param("companyId") Long companyId,
        @Param("evaluatorType") EvaluatorType evaluatorType,
        Pageable pageable);
}

