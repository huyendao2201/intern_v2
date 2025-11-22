package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegistrationService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final LecturerRepository lecturerRepository;
    private final CompanyRepository companyRepository;
    private final UserService userService;

    @Transactional
    public Student createStudentProfile(Student studentData) {
        User user = userService.getCurrentUserOrThrow();
        
        // Check if student already exists
        if (studentRepository.findByUser(user).isPresent()) {
            throw new RuntimeException("Student profile already exists");
        }
        
        // Check if student code already exists
        if (studentData.getStudentCode() != null && 
            studentRepository.existsByStudentCode(studentData.getStudentCode())) {
            throw new RuntimeException("Mã sinh viên đã tồn tại");
        }
        
        // Update user role
        user.setRole(User.Role.STUDENT);
        userRepository.save(user);
        
        // Create student profile
        Student student = new Student();
        student.setUser(user);
        student.setStudentCode(studentData.getStudentCode());
        student.setClassName(studentData.getClassName());
        student.setPhone(studentData.getPhone());
        student.setAddress(studentData.getAddress());
        
        return studentRepository.save(student);
    }

    @Transactional
    public Lecturer createLecturerProfile(Lecturer lecturerData) {
        User user = userService.getCurrentUserOrThrow();
        
        // Check if lecturer already exists
        if (lecturerRepository.findByUser(user).isPresent()) {
            throw new RuntimeException("Lecturer profile already exists");
        }
        
        // Check if lecturer code already exists
        if (lecturerData.getLecturerCode() != null && 
            lecturerRepository.findByLecturerCode(lecturerData.getLecturerCode()).isPresent()) {
            throw new RuntimeException("Mã giảng viên đã tồn tại");
        }
        
        // Update user role
        user.setRole(User.Role.LECTURER);
        userRepository.save(user);
        
        // Create lecturer profile
        Lecturer lecturer = new Lecturer();
        lecturer.setUser(user);
        lecturer.setLecturerCode(lecturerData.getLecturerCode());
        lecturer.setPhone(lecturerData.getPhone());
        lecturer.setDepartment(lecturerData.getDepartment());
        
        return lecturerRepository.save(lecturer);
    }

    @Transactional
    public Company createCompanyProfile(Company companyData) {
        User user = userService.getCurrentUserOrThrow();
        
        // Check if company already exists
        if (companyRepository.findByUser(user).isPresent()) {
            throw new RuntimeException("Company profile already exists");
        }
        
        // Update user role
        user.setRole(User.Role.COMPANY);
        userRepository.save(user);
        
        // Create company profile
        Company company = new Company();
        company.setUser(user);
        company.setName(companyData.getName());
        company.setIndustry(companyData.getIndustry());
        company.setAddress(companyData.getAddress());
        company.setPhone(companyData.getPhone());
        company.setEmail(companyData.getEmail());
        company.setWebsite(companyData.getWebsite());
        company.setContactPerson(companyData.getContactPerson());
        company.setDescription(companyData.getDescription());
        company.setApprovalStatus(Company.ApprovalStatus.PENDING);
        
        return companyRepository.save(company);
    }
}

