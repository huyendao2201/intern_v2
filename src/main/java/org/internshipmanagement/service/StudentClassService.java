package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.Lecturer;
import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.StudentClass;
import org.internshipmanagement.repository.LecturerRepository;
import org.internshipmanagement.repository.StudentClassRepository;
import org.internshipmanagement.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentClassService {

    private final StudentClassRepository classRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;

    /**
     * Get all classes with pagination
     */
    public Page<StudentClass> getAllClasses(Pageable pageable) {
        return classRepository.findAll(pageable);
    }

    /**
     * Search classes by keyword
     */
    public Page<StudentClass> searchClasses(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return classRepository.findAll(pageable);
        }
        return classRepository.searchClasses(keyword.trim(), pageable);
    }

    /**
     * Search classes by status and keyword
     */
    public Page<StudentClass> searchClassesByStatus(Boolean isActive, String keyword, Pageable pageable) {
        if (isActive == null) {
            return searchClasses(keyword, pageable);
        }
        return classRepository.searchClassesByStatus(isActive, keyword, pageable);
    }

    /**
     * Get active classes
     */
    public List<StudentClass> getActiveClasses() {
        return classRepository.findByIsActiveTrue();
    }

    /**
     * Get class by ID
     */
    public Optional<StudentClass> getClassById(Long id) {
        return classRepository.findById(id);
    }

    /**
     * Get class by code
     */
    public Optional<StudentClass> getClassByCode(String classCode) {
        return classRepository.findByClassCode(classCode);
    }

    /**
     * Create new class
     */
    @Transactional
    public StudentClass createClass(StudentClass studentClass) {
        // Validate class code
        if (classRepository.existsByClassCode(studentClass.getClassCode())) {
            throw new RuntimeException("Mã lớp đã tồn tại: " + studentClass.getClassCode());
        }

        // Set default values
        if (studentClass.getIsActive() == null) {
            studentClass.setIsActive(true);
        }
        if (studentClass.getTotalStudents() == null) {
            studentClass.setTotalStudents(0);
        }

        log.info("Creating new class: {}", studentClass.getClassCode());
        return classRepository.save(studentClass);
    }

    /**
     * Update class
     */
    @Transactional
    public StudentClass updateClass(Long id, StudentClass updatedClass) {
        StudentClass existingClass = classRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));

        // Check if class code is changed and already exists
        if (!existingClass.getClassCode().equals(updatedClass.getClassCode())) {
            if (classRepository.existsByClassCode(updatedClass.getClassCode())) {
                throw new RuntimeException("Mã lớp đã tồn tại: " + updatedClass.getClassCode());
            }
        }

        // Update fields
        existingClass.setClassCode(updatedClass.getClassCode());
        existingClass.setClassName(updatedClass.getClassName());
        existingClass.setAcademicYear(updatedClass.getAcademicYear());
        existingClass.setMajor(updatedClass.getMajor());
        existingClass.setDepartment(updatedClass.getDepartment());
        existingClass.setDescription(updatedClass.getDescription());
        existingClass.setIsActive(updatedClass.getIsActive());
        existingClass.setClassAdvisor(updatedClass.getClassAdvisor());

        log.info("Updated class: {}", existingClass.getClassCode());
        return classRepository.save(existingClass);
    }

    /**
     * Delete class
     */
    @Transactional
    public void deleteClass(Long id) {
        StudentClass studentClass = classRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));

        // Check if class has students
        List<Student> students = studentRepository.findByStudentClass(studentClass);
        if (!students.isEmpty()) {
            throw new RuntimeException("Không thể xóa lớp có sinh viên. Vui lòng chuyển sinh viên sang lớp khác trước.");
        }

        log.info("Deleting class: {}", studentClass.getClassCode());
        classRepository.delete(studentClass);
    }

    /**
     * Assign class advisor (lecturer)
     */
    @Transactional
    public StudentClass assignClassAdvisor(Long classId, Long lecturerId) {
        StudentClass studentClass = classRepository.findById(classId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));

        Lecturer lecturer = lecturerRepository.findById(lecturerId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy giảng viên"));

        studentClass.setClassAdvisor(lecturer);
        log.info("Assigned lecturer {} to class {}", lecturer.getUser().getName(), studentClass.getClassCode());
        
        return classRepository.save(studentClass);
    }

    /**
     * Get students in a class
     */
    public List<Student> getStudentsInClass(Long classId) {
        StudentClass studentClass = classRepository.findById(classId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
        
        return studentRepository.findByStudentClass(studentClass);
    }

    /**
     * Update total students count
     */
    @Transactional
    public void updateTotalStudents(Long classId) {
        StudentClass studentClass = classRepository.findById(classId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
        
        List<Student> students = studentRepository.findByStudentClass(studentClass);
        studentClass.setTotalStudents(students.size());
        classRepository.save(studentClass);
        
        log.info("Updated total students for class {}: {}", studentClass.getClassCode(), students.size());
    }

    /**
     * Get classes by department
     */
    public List<StudentClass> getClassesByDepartment(String department) {
        return classRepository.findByDepartment(department);
    }

    /**
     * Get classes by major
     */
    public List<StudentClass> getClassesByMajor(String major) {
        return classRepository.findByMajor(major);
    }

    /**
     * Get classes by advisor
     */
    public List<StudentClass> getClassesByAdvisor(Long lecturerId) {
        return classRepository.findByClassAdvisorId(lecturerId);
    }

    /**
     * Toggle class active status
     */
    @Transactional
    public StudentClass toggleClassStatus(Long classId) {
        StudentClass studentClass = classRepository.findById(classId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
        
        studentClass.setIsActive(!studentClass.getIsActive());
        log.info("Toggled class {} status to: {}", studentClass.getClassCode(), studentClass.getIsActive());
        
        return classRepository.save(studentClass);
    }
}
