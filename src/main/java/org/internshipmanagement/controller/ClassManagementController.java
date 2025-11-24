package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.dto.StudentBulkImportResult;
import org.internshipmanagement.dto.StudentImportDTO;
import org.internshipmanagement.model.Lecturer;
import org.internshipmanagement.model.Student;
import org.internshipmanagement.model.StudentClass;
import org.internshipmanagement.repository.LecturerRepository;
import org.internshipmanagement.service.StudentClassService;
import org.internshipmanagement.service.StudentImportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin/classes")
@RequiredArgsConstructor
@Slf4j
public class ClassManagementController {

    private final StudentClassService classService;
    private final StudentImportService studentImportService;
    private final LecturerRepository lecturerRepository;

    /**
     * List all classes
     */
    @GetMapping
    public String listClasses(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Boolean isActive,
                             Model model) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("classCode").ascending());
        Page<StudentClass> classes;
        
        if (isActive != null) {
            classes = classService.searchClassesByStatus(isActive, keyword, pageable);
        } else {
            classes = classService.searchClasses(keyword, pageable);
        }
        
        model.addAttribute("classes", classes);
        model.addAttribute("keyword", keyword);
        model.addAttribute("isActive", isActive);
        
        return "admin/class-list";
    }

    /**
     * Show create class form
     */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("studentClass", new StudentClass());
        model.addAttribute("lecturers", lecturerRepository.findAll());
        return "admin/class-form";
    }

    /**
     * Create new class
     */
    @PostMapping("/create")
    public String createClass(@ModelAttribute StudentClass studentClass,
                             @RequestParam(required = false) Long classAdvisorId,
                             RedirectAttributes redirectAttributes) {
        try {
            // Set class advisor if provided
            if (classAdvisorId != null && classAdvisorId > 0) {
                Lecturer lecturer = lecturerRepository.findById(classAdvisorId)
                    .orElse(null);
                studentClass.setClassAdvisor(lecturer);
            }
            
            classService.createClass(studentClass);
            redirectAttributes.addFlashAttribute("success", 
                "Đã tạo lớp: " + studentClass.getClassCode());
            log.info("Created class: {}", studentClass.getClassCode());
            return "redirect:/admin/classes";
        } catch (Exception e) {
            log.error("Error creating class", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/classes/create";
        }
    }

    /**
     * Show class details
     */
    @GetMapping("/{id}")
    public String showClassDetails(@PathVariable Long id, Model model) {
        try {
            StudentClass studentClass = classService.getClassById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
            
            List<Student> students = classService.getStudentsInClass(id);
            List<Lecturer> lecturers = lecturerRepository.findAll();
            
            model.addAttribute("studentClass", studentClass);
            model.addAttribute("students", students);
            model.addAttribute("lecturers", lecturers);
            
            return "admin/class-detail";
        } catch (Exception e) {
            log.error("Error loading class details", e);
            return "redirect:/admin/classes";
        }
    }

    /**
     * Show edit class form
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            StudentClass studentClass = classService.getClassById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp với ID: " + id));
            
            List<Lecturer> lecturers = lecturerRepository.findAll();
            
            log.info("Loading edit form for class: {} with {} lecturers", studentClass.getClassCode(), lecturers.size());
            
            model.addAttribute("studentClass", studentClass);
            model.addAttribute("lecturers", lecturers);
            
            return "admin/class-form";
        } catch (Exception e) {
            log.error("Error loading class for edit: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/classes";
        }
    }

    /**
     * Update class
     */
    @PostMapping("/{id}/update")
    public String updateClass(@PathVariable Long id,
                             @ModelAttribute StudentClass studentClass,
                             @RequestParam(required = false) Long classAdvisorId,
                             RedirectAttributes redirectAttributes) {
        try {
            // Set class advisor if provided
            if (classAdvisorId != null && classAdvisorId > 0) {
                Lecturer lecturer = lecturerRepository.findById(classAdvisorId)
                    .orElse(null);
                studentClass.setClassAdvisor(lecturer);
            } else {
                studentClass.setClassAdvisor(null);
            }
            
            classService.updateClass(id, studentClass);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật lớp!");
            log.info("Updated class: {}", studentClass.getClassCode());
            return "redirect:/admin/classes/" + id;
        } catch (Exception e) {
            log.error("Error updating class", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/classes/" + id + "/edit";
        }
    }

    /**
     * Delete class
     */
    @PostMapping("/{id}/delete")
    public String deleteClass(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        try {
            classService.deleteClass(id);
            redirectAttributes.addFlashAttribute("success", "Đã xóa lớp!");
        } catch (Exception e) {
            log.error("Error deleting class", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/classes";
    }

    /**
     * Toggle class status
     */
    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        try {
            StudentClass studentClass = classService.toggleClassStatus(id);
            String status = studentClass.getIsActive() ? "kích hoạt" : "vô hiệu hóa";
            redirectAttributes.addFlashAttribute("success", "Đã " + status + " lớp!");
        } catch (Exception e) {
            log.error("Error toggling class status", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/classes/" + id;
    }

    /**
     * Assign class advisor
     */
    @PostMapping("/{id}/assign-advisor")
    public String assignAdvisor(@PathVariable Long id,
                               @RequestParam Long lecturerId,
                               RedirectAttributes redirectAttributes) {
        try {
            classService.assignClassAdvisor(id, lecturerId);
            redirectAttributes.addFlashAttribute("success", "Đã phân công giảng viên chủ nhiệm!");
        } catch (Exception e) {
            log.error("Error assigning advisor", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/classes/" + id;
    }

    /**
     * Show import students form for a specific class
     */
    @GetMapping("/{id}/import-students")
    public String showImportStudentsForm(@PathVariable Long id, Model model) {
        try {
            StudentClass studentClass = classService.getClassById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
            
            model.addAttribute("studentClass", studentClass);
            model.addAttribute("studentDTO", new StudentImportDTO());
            
            return "admin/class-import-students";
        } catch (Exception e) {
            log.error("Error loading import form", e);
            return "redirect:/admin/classes/" + id;
        }
    }

    /**
     * Import students for a specific class from Excel
     */
    @PostMapping("/{id}/import-excel")
    public String importStudentsForClass(@PathVariable Long id,
                                        @RequestParam("file") MultipartFile file,
                                        RedirectAttributes redirectAttributes) {
        try {
            StudentClass studentClass = classService.getClassById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
            
            if (file.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Vui lòng chọn file Excel!");
                return "redirect:/admin/classes/" + id + "/import-students";
            }

            String filename = file.getOriginalFilename();
            if (filename == null || !filename.toLowerCase().endsWith(".xlsx")) {
                redirectAttributes.addFlashAttribute("error", 
                    "File không hợp lệ! Vui lòng chọn file Excel (.xlsx)");
                return "redirect:/admin/classes/" + id + "/import-students";
            }

            // Import with class context
            StudentBulkImportResult result = studentImportService.importFromExcelForClass(file, id, studentClass.getClassCode());
            
            // Update total students count
            classService.updateTotalStudents(id);
            
            if (result.hasErrors()) {
                redirectAttributes.addFlashAttribute("warning", 
                    String.format("Import hoàn tất: %d thành công, %d thất bại", 
                        result.getSuccessCount(), result.getFailureCount()));
                redirectAttributes.addFlashAttribute("importResult", result);
            } else {
                redirectAttributes.addFlashAttribute("success", 
                    String.format("Import thành công %d sinh viên vào lớp %s!", 
                        result.getSuccessCount(), studentClass.getClassCode()));
            }
            
            log.info("Imported {} students to class {}", 
                result.getSuccessCount(), studentClass.getClassCode());
            
        } catch (IOException e) {
            log.error("Error reading Excel file", e);
            redirectAttributes.addFlashAttribute("error", 
                "Lỗi đọc file Excel: " + e.getMessage());
        } catch (Exception e) {
            log.error("Error importing students", e);
            redirectAttributes.addFlashAttribute("error", 
                "Lỗi import sinh viên: " + e.getMessage());
        }
        
        return "redirect:/admin/classes/" + id + "/import-students";
    }

    /**
     * Add single student to class manually
     */
    @PostMapping("/{id}/add-student")
    public String addStudentToClass(@PathVariable Long id,
                                   @ModelAttribute StudentImportDTO studentDTO,
                                   RedirectAttributes redirectAttributes) {
        try {
            StudentClass studentClass = classService.getClassById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp"));
            
            // Set class name from StudentClass
            studentDTO.setClassName(studentClass.getClassCode());
            
            Student student = studentImportService.addStudent(studentDTO);
            studentImportService.assignStudentToClass(student.getStudentCode(), id);
            
            // Update total students count
            classService.updateTotalStudents(id);
            
            redirectAttributes.addFlashAttribute("success", 
                "Đã thêm sinh viên: " + studentDTO.getFullName());
            log.info("Added student {} to class {}", 
                studentDTO.getStudentCode(), studentClass.getClassCode());
                
        } catch (Exception e) {
            log.error("Error adding student to class", e);
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        
        return "redirect:/admin/classes/" + id + "/import-students";
    }
}
