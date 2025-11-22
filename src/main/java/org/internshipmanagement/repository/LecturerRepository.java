package org.internshipmanagement.repository;

import org.internshipmanagement.model.Lecturer;
import org.internshipmanagement.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LecturerRepository extends JpaRepository<Lecturer, Long> {
    Optional<Lecturer> findByUser(User user);
    
    @Query("SELECT l FROM Lecturer l LEFT JOIN FETCH l.user WHERE l.user = :user")
    Optional<Lecturer> findByUserWithJoins(@Param("user") User user);
    
    Optional<Lecturer> findByLecturerCode(String lecturerCode);
    
    @Query("SELECT l FROM Lecturer l WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(l.lecturerCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(l.department) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Lecturer> findAllWithFilter(@Param("keyword") String keyword, Pageable pageable);
}

