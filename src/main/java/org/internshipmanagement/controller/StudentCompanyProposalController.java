package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.InternshipPeriodRepository;
import org.internshipmanagement.service.StudentCompanyProposalService;
import org.internshipmanagement.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class StudentCompanyProposalController {
    
    private final StudentCompanyProposalService proposalService;
    private final StudentService studentService;
    private final InternshipPeriodRepository periodRepository;
    
    /**
     * Student: View proposal form
     */
    @GetMapping("/student/propose-company")
    public String proposeCompanyForm(Model model) {
        try {
            Student student = studentService.getCurrentStudent()
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            List<InternshipPeriod> activePeriods = periodRepository.findAll().stream()
                .filter(InternshipPeriod::getActive)
                .toList();
            
            model.addAttribute("periods", activePeriods);
            model.addAttribute("proposal", new StudentCompanyProposal());
            
        } catch (Exception e) {
            log.error("Error loading propose company form", e);
            model.addAttribute("error", e.getMessage());
        }
        
        return "student/propose-company";
    }
    
    /**
     * Student: Submit proposal
     */
    @PostMapping("/student/propose-company")
    public String submitProposal(@ModelAttribute StudentCompanyProposal proposal,
                                 @RequestParam("periodId") Long periodId,
                                 @RequestParam(value = "acceptanceLetter", required = false) MultipartFile acceptanceLetter,
                                 @RequestParam(value = "additionalDocument", required = false) MultipartFile additionalDocument,
                                 RedirectAttributes redirectAttributes) {
        try {
            Student student = studentService.getCurrentStudent()
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            InternshipPeriod period = periodRepository.findById(periodId)
                .orElseThrow(() -> new RuntimeException("Period not found"));
            
            proposal.setStudent(student);
            proposal.setPeriod(period);
            
            proposalService.submitProposal(proposal, acceptanceLetter, additionalDocument);
            
            redirectAttributes.addFlashAttribute("success", 
                "Đề xuất công ty đã được gửi thành công! Vui lòng chờ phê duyệt.");
            
            return "redirect:/student/my-proposals";
            
        } catch (Exception e) {
            log.error("Error submitting proposal", e);
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/student/propose-company";
        }
    }
    
    /**
     * Student: View my proposals
     */
    @GetMapping("/student/my-proposals")
    public String myProposals(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             Model model) {
        try {
            Student student = studentService.getCurrentStudent()
                .orElseThrow(() -> new RuntimeException("Student not found"));
            
            Pageable pageable = PageRequest.of(page, size, Sort.by("submittedAt").descending());
            Page<StudentCompanyProposal> proposals = proposalService.getStudentProposals(student, pageable);
            
            model.addAttribute("proposals", proposals);
            
        } catch (Exception e) {
            log.error("Error loading proposals", e);
            model.addAttribute("error", e.getMessage());
        }
        
        return "student/my-proposals";
    }
    
    // Admin methods moved to AdminController
    
    /**
     * View proposal details
     */
    @GetMapping("/proposal/{id}")
    public String viewProposal(@PathVariable Long id, Model model) {
        try {
            StudentCompanyProposal proposal = proposalService.getProposalById(id);
            model.addAttribute("proposal", proposal);
            
        } catch (Exception e) {
            log.error("Error loading proposal", e);
            model.addAttribute("error", e.getMessage());
        }
        
        return "proposal-details";
    }
}
