package org.internshipmanagement.repository;

import org.internshipmanagement.model.InternshipProgress;
import org.internshipmanagement.model.InternshipRegistration;
import org.internshipmanagement.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InternshipProgressRepository extends JpaRepository<InternshipProgress, Long> {
    List<InternshipProgress> findByStudent(Student student);
    List<InternshipProgress> findByRegistration(InternshipRegistration registration);
    List<InternshipProgress> findByRegistrationAndWeek(InternshipRegistration registration, Integer week);
}

