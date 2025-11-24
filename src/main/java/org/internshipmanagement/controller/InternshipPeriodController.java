package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.Company;
import org.internshipmanagement.model.InternshipPeriod;
import org.internshipmanagement.model.InternshipRegistration;
import org.internshipmanagement.model.ReportPeriod;
import org.internshipmanagement.model.StudentCompanyProposal;
import org.internshipmanagement.repository.InternshipPeriodRepository;
import org.internshipmanagement.repository.InternshipRegistrationRepository;
import org.internshipmanagement.repository.ReportPeriodRepository;
import org.internshipmanagement.service.StudentCompanyProposalService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@Slf4j
public class InternshipPeriodController {
    
    private final InternshipPeriodRepository periodRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final ReportPeriodRepository reportPeriodRepository;
    private final StudentCompanyProposalService proposalService;
    
    /**
     * View period details with students, reports, and progress
     */
    @GetMapping("/periods/{id}/details")
    public String periodDetails(@PathVariable Long id,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long companyId,
                               @RequestParam(required = false) String status,
                               Model model) {
        // Set default values first
        model.addAttribute("registrations", Page.empty());
        model.addAttribute("reportPeriods", List.of());
        model.addAttribute("proposals", List.of());
        model.addAttribute("pendingProposalsCount", 0L);
        model.addAttribute("totalStudents", 0L);
        model.addAttribute("approvedStudents", 0L);
        model.addAttribute("pendingStudents", 0L);
        
        InternshipPeriod period = null;
        try {
            log.info("=== Loading period details for ID: {} ===", id);
            
            // Get period
            period = periodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đợt thực tập với ID: " + id));
            
            log.info("Found period: {} (ID: {})", period.getName(), period.getId());
            model.addAttribute("period", period);
            
            // Get registrations for this period with pagination (WITH JOIN FETCH)
            try {
                log.info("Fetching registrations for period with joins...");
                List<InternshipRegistration> allRegistrations = 
                    registrationRepository.findByPeriodWithJoins(period);
                
                if (allRegistrations == null) {
                    log.warn("Registrations list is null, using empty list");
                    allRegistrations = List.of();
                }
                
                // Filter out any null entries
                allRegistrations = allRegistrations.stream()
                    .filter(reg -> reg != null)
                    .toList();
                
                log.info("Found {} total registrations (after filtering nulls)", allRegistrations.size());
                
                // Apply filters
                if (keyword != null && !keyword.trim().isEmpty()) {
                    String searchTerm = keyword.trim().toLowerCase();
                    allRegistrations = allRegistrations.stream()
                        .filter(reg -> {
                            if (reg.getStudent() != null) {
                                String studentCode = reg.getStudent().getStudentCode();
                                String studentName = reg.getStudent().getUser() != null ? reg.getStudent().getUser().getName() : "";
                                String studentEmail = reg.getStudent().getUser() != null ? reg.getStudent().getUser().getEmail() : "";
                                return (studentCode != null && studentCode.toLowerCase().contains(searchTerm)) ||
                                       (studentName != null && studentName.toLowerCase().contains(searchTerm)) ||
                                       (studentEmail != null && studentEmail.toLowerCase().contains(searchTerm));
                            }
                            return false;
                        })
                        .toList();
                    log.info("After keyword filter: {} registrations", allRegistrations.size());
                }
                
                if (companyId != null) {
                    allRegistrations = allRegistrations.stream()
                        .filter(reg -> reg.getCompany() != null && reg.getCompany().getId().equals(companyId))
                        .toList();
                    log.info("After company filter: {} registrations", allRegistrations.size());
                }
                
                if (status != null && !status.isEmpty()) {
                    try {
                        InternshipRegistration.RegistrationStatus filterStatus = 
                            InternshipRegistration.RegistrationStatus.valueOf(status.toUpperCase());
                        allRegistrations = allRegistrations.stream()
                            .filter(reg -> reg.getStatus() == filterStatus)
                            .toList();
                        log.info("After status filter: {} registrations", allRegistrations.size());
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid status filter: {}", status);
                    }
                }
                
                // Manual pagination with bounds checking
                Pageable pageable = PageRequest.of(page, size);
                int start = Math.min((int) pageable.getOffset(), allRegistrations.size());
                int end = Math.min((start + pageable.getPageSize()), allRegistrations.size());
                
                List<InternshipRegistration> pageContent = start < allRegistrations.size() 
                    ? allRegistrations.subList(start, end) 
                    : List.of();
                    
                Page<InternshipRegistration> registrations = new PageImpl<>(
                    pageContent, pageable, allRegistrations.size());
                
                log.info("Showing page {} with {} registrations", page, pageContent.size());
                model.addAttribute("registrations", registrations);
            } catch (Exception e) {
                log.error("Error loading registrations: {}", e.getMessage(), e);
                e.printStackTrace();
                Pageable pageable = PageRequest.of(page, size);
                model.addAttribute("registrations", Page.empty(pageable));
            }
            
            // Get report periods for this internship period (WITH JOIN FETCH)
            try {
                log.info("Fetching report periods with joins...");
                List<ReportPeriod> reportPeriods = reportPeriodRepository.findByPeriodWithJoins(period);
                
                if (reportPeriods == null) {
                    log.warn("Report periods list is null, using empty list");
                    reportPeriods = List.of();
                }
                
                // Filter out any null entries
                reportPeriods = reportPeriods.stream()
                    .filter(rp -> rp != null)
                    .toList();
                
                log.info("Found {} report periods (after filtering nulls)", reportPeriods.size());
                model.addAttribute("reportPeriods", reportPeriods);
            } catch (Exception e) {
                log.error("Error loading report periods: {}", e.getMessage(), e);
                e.printStackTrace();
                model.addAttribute("reportPeriods", List.of());
            }
            
            // Calculate statistics
            try {
                log.info("Calculating statistics...");
                long totalStudents = 0;
                long approvedStudents = 0;
                long pendingStudents = 0;
                
                try {
                    totalStudents = registrationRepository.countByPeriod(period);
                } catch (Exception e) {
                    log.warn("Error counting total students: {}", e.getMessage());
                }
                
                try {
                    approvedStudents = registrationRepository.countByPeriodAndStatus(
                        period, InternshipRegistration.RegistrationStatus.APPROVED);
                } catch (Exception e) {
                    log.warn("Error counting approved students: {}", e.getMessage());
                }
                
                try {
                    pendingStudents = registrationRepository.countByPeriodAndStatus(
                        period, InternshipRegistration.RegistrationStatus.PENDING);
                } catch (Exception e) {
                    log.warn("Error counting pending students: {}", e.getMessage());
                }
                
                model.addAttribute("totalStudents", totalStudents);
                model.addAttribute("approvedStudents", approvedStudents);
                model.addAttribute("pendingStudents", pendingStudents);
                
                log.info("Statistics: total={}, approved={}, pending={}", 
                    totalStudents, approvedStudents, pendingStudents);
            } catch (Exception e) {
                log.error("Error calculating statistics: {}", e.getMessage(), e);
                model.addAttribute("totalStudents", 0L);
                model.addAttribute("approvedStudents", 0L);
                model.addAttribute("pendingStudents", 0L);
            }
            
            // Get proposals for this period
            try {
                log.info("Fetching company proposals for period...");
                List<StudentCompanyProposal> proposals = proposalService.getProposalsByPeriod(id);
                long pendingProposalsCount = proposals.stream()
                    .filter(p -> p.getStatus() == StudentCompanyProposal.ApprovalStatus.PENDING)
                    .count();
                
                model.addAttribute("proposals", proposals);
                model.addAttribute("pendingProposalsCount", pendingProposalsCount);
                log.info("Found {} proposals ({} pending)", proposals.size(), pendingProposalsCount);
            } catch (Exception e) {
                log.error("Error loading proposals: {}", e.getMessage(), e);
                model.addAttribute("proposals", List.of());
                model.addAttribute("pendingProposalsCount", 0L);
            }
            
            log.info("=== Successfully loaded details for period: {} ===", period.getName());
            
            // Get all companies for filter dropdown
            try {
                List<Company> companies = registrationRepository.findByPeriodWithJoins(period).stream()
                    .map(InternshipRegistration::getCompany)
                    .filter(c -> c != null)
                    .distinct()
                    .toList();
                model.addAttribute("companies", companies);
            } catch (Exception e) {
                log.error("Error loading companies for filter: {}", e.getMessage());
                model.addAttribute("companies", List.of());
            }
            
            // Add filter parameters to model
            model.addAttribute("keyword", keyword);
            model.addAttribute("selectedCompanyId", companyId);
            model.addAttribute("selectedStatus", status);
            
        } catch (Exception e) {
            log.error("=== ERROR loading period details ===");
            log.error("Error message: {}", e.getMessage());
            log.error("Error class: {}", e.getClass().getName());
            e.printStackTrace();
            
            // Ensure period is in model even if there's an error
            if (period != null) {
                model.addAttribute("period", period);
            }
            
            model.addAttribute("error", "Lỗi khi tải chi tiết đợt thực tập: " + e.getMessage());
            model.addAttribute("companies", List.of());
        }
        
        return "admin/period-details";
    }
}
