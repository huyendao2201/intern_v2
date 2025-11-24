package org.internshipmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StudentCompanyProposalService {
    
    private final StudentCompanyProposalRepository proposalRepository;
    private final CompanyRepository companyRepository;
    private final InternshipRegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    
    private static final String UPLOAD_DIR = "uploads/proposals/";
    
    /**
     * Submit a new company proposal
     */
    @Transactional
    public StudentCompanyProposal submitProposal(StudentCompanyProposal proposal, 
                                                 MultipartFile acceptanceLetter,
                                                 MultipartFile additionalDocument) {
        // Validate student doesn't already have active proposal for this period
        if (proposalRepository.existsActiveProposalByStudentAndPeriod(proposal.getStudent(), proposal.getPeriod())) {
            throw new RuntimeException("Bạn đã có đơn đăng ký công ty cho đợt thực tập này");
        }
        
        // Upload files
        if (acceptanceLetter != null && !acceptanceLetter.isEmpty()) {
            String filePath = saveFile(acceptanceLetter, "acceptance");
            proposal.setAcceptanceLetterPath(filePath);
        }
        
        if (additionalDocument != null && !additionalDocument.isEmpty()) {
            String filePath = saveFile(additionalDocument, "additional");
            proposal.setAdditionalDocumentPath(filePath);
        }
        
        proposal.setStatus(StudentCompanyProposal.ApprovalStatus.PENDING);
        proposal.setSubmittedAt(LocalDateTime.now());
        
        StudentCompanyProposal saved = proposalRepository.save(proposal);
        
        // Audit log
        auditLogService.logAction(
            AuditLog.Action.COMPANY_CREATED,
            "StudentCompanyProposal",
            saved.getId(),
            saved.getCompanyName(),
            "Sinh viên " + saved.getStudent().getUser().getName() + " đề xuất công ty " + saved.getCompanyName()
        );
        
        // Notify lecturer/admin
        notifyReviewers(saved);
        
        log.info("Student {} submitted company proposal: {}", 
            saved.getStudent().getId(), saved.getCompanyName());
        
        return saved;
    }
    
    /**
     * Get student's proposals
     */
    public List<StudentCompanyProposal> getStudentProposals(Student student) {
        return proposalRepository.findByStudent(student);
    }
    
    public Page<StudentCompanyProposal> getStudentProposals(Student student, Pageable pageable) {
        return proposalRepository.findByStudent(student, pageable);
    }
    
    /**
     * Get all proposals (for admin/lecturer)
     */
    public Page<StudentCompanyProposal> getAllProposals(String keyword, 
                                                        StudentCompanyProposal.ApprovalStatus status,
                                                        Long periodId,
                                                        Pageable pageable) {
        return proposalRepository.searchProposals(keyword, status, periodId, pageable);
    }
    
    /**
     * Get pending proposals count
     */
    public long getPendingProposalsCount() {
        return proposalRepository.countByStatus(StudentCompanyProposal.ApprovalStatus.PENDING);
    }
    
    /**
     * Get proposals by period ID with JOIN FETCH
     */
    public List<StudentCompanyProposal> getProposalsByPeriod(Long periodId) {
        InternshipPeriod period = new InternshipPeriod();
        period.setId(periodId);
        return proposalRepository.findByPeriodWithJoins(period);
    }
    
    /**
     * Approve proposal and create company + registration
     */
    @Transactional
    public StudentCompanyProposal approveProposal(Long proposalId, User approver) {
        StudentCompanyProposal proposal = proposalRepository.findById(proposalId)
            .orElseThrow(() -> new RuntimeException("Proposal not found"));
        
        if (proposal.getStatus() != StudentCompanyProposal.ApprovalStatus.PENDING &&
            proposal.getStatus() != StudentCompanyProposal.ApprovalStatus.UNDER_REVIEW) {
            throw new RuntimeException("Proposal đã được xử lý");
        }
        
        // Check if student already has registration for this period
        if (registrationRepository.existsByStudentAndPeriod(proposal.getStudent(), proposal.getPeriod())) {
            throw new RuntimeException("Sinh viên đã có đơn đăng ký thực tập cho đợt này. Không thể duyệt đề xuất.");
        }
        
        // Create company
        Company company = createCompanyFromProposal(proposal);
        company = companyRepository.save(company);
        
        // Create registration
        InternshipRegistration registration = new InternshipRegistration();
        registration.setStudent(proposal.getStudent());
        registration.setCompany(company);
        registration.setPeriod(proposal.getPeriod());
        registration.setStatus(InternshipRegistration.RegistrationStatus.PENDING);
        registration.setCompanyApproved(true); // Auto-approved since student proposed
        registration.setAdminApproved(false);
        registration = registrationRepository.save(registration);
        
        // Update proposal
        proposal.setStatus(StudentCompanyProposal.ApprovalStatus.APPROVED);
        proposal.setApprovedBy(approver);
        proposal.setReviewedAt(LocalDateTime.now());
        proposal.setCreatedCompany(company);
        proposal.setRegistration(registration);
        
        StudentCompanyProposal saved = proposalRepository.save(proposal);
        
        // Audit log
        auditLogService.logAction(
            AuditLog.Action.COMPANY_APPROVED,
            "StudentCompanyProposal",
            saved.getId(),
            saved.getCompanyName(),
            "Phê duyệt đề xuất công ty của sinh viên " + saved.getStudent().getUser().getName()
        );
        
        // Notify student
        notificationService.createNotification(
            saved.getStudent().getUser(),
            Notification.NotificationType.COMPANY_APPROVED,
            "✅ Đề xuất công ty được duyệt",
            "Đề xuất công ty " + saved.getCompanyName() + " đã được phê duyệt. Đơn đăng ký thực tập đã được tạo.",
            "/student/dashboard",
            "StudentCompanyProposal",
            saved.getId(),
            Notification.Priority.HIGH
        );
        
        log.info("Proposal {} approved by {}", proposalId, approver.getEmail());
        
        return saved;
    }
    
    /**
     * Reject proposal
     */
    @Transactional
    public StudentCompanyProposal rejectProposal(Long proposalId, String reason, User reviewer) {
        StudentCompanyProposal proposal = proposalRepository.findById(proposalId)
            .orElseThrow(() -> new RuntimeException("Proposal not found"));
        
        proposal.setStatus(StudentCompanyProposal.ApprovalStatus.REJECTED);
        proposal.setRejectionReason(reason);
        proposal.setApprovedBy(reviewer);
        proposal.setReviewedAt(LocalDateTime.now());
        
        StudentCompanyProposal saved = proposalRepository.save(proposal);
        
        // Audit log
        auditLogService.logAction(
            AuditLog.Action.COMPANY_REJECTED,
            "StudentCompanyProposal",
            saved.getId(),
            saved.getCompanyName(),
            "Từ chối đề xuất công ty của sinh viên " + saved.getStudent().getUser().getName()
        );
        
        // Notify student
        notificationService.createNotification(
            saved.getStudent().getUser(),
            Notification.NotificationType.COMPANY_REJECTED,
            "❌ Đề xuất công ty bị từ chối",
            "Đề xuất công ty " + saved.getCompanyName() + " đã bị từ chối. Lý do: " + reason,
            "/student/my-proposals",
            "StudentCompanyProposal",
            saved.getId(),
            Notification.Priority.HIGH
        );
        
        log.info("Proposal {} rejected by {}", proposalId, reviewer.getEmail());
        
        return saved;
    }
    
    /**
     * Get proposal by ID
     */
    public StudentCompanyProposal getProposalById(Long id) {
        return proposalRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Proposal not found"));
    }
    
    // Helper methods
    
    private Company createCompanyFromProposal(StudentCompanyProposal proposal) {
        Company company = new Company();
        company.setName(proposal.getCompanyName());
        company.setAddress(proposal.getCompanyAddress());
        company.setPhone(proposal.getCompanyPhone());
        company.setEmail(proposal.getCompanyEmail());
        company.setWebsite(proposal.getCompanyWebsite());
        company.setDescription(proposal.getCompanyDescription());
        company.setIndustry(proposal.getIndustry());
        company.setApprovalStatus(Company.ApprovalStatus.APPROVED); // Auto-approved
        
        // Create User account for company if email is provided
        if (proposal.getCompanyEmail() != null && !proposal.getCompanyEmail().isEmpty()) {
            User companyUser = userRepository.findByEmail(proposal.getCompanyEmail())
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(proposal.getCompanyEmail());
                    newUser.setName(proposal.getCompanyName());
                    newUser.setRole(User.Role.COMPANY);
                    return userRepository.save(newUser);
                });
            company.setUser(companyUser);
            log.info("Created/assigned user account for company: {}", proposal.getCompanyEmail());
        }
        
        return company;
    }
    
    private void notifyReviewers(StudentCompanyProposal proposal) {
        // Notify lecturer if assigned
        if (proposal.getPeriod().getLecturer() != null) {
            notificationService.createNotification(
                proposal.getPeriod().getLecturer().getUser(),
                Notification.NotificationType.COMPANY_PENDING,
                "📋 Đề xuất công ty mới",
                "Sinh viên " + proposal.getStudent().getUser().getName() + 
                    " đã đề xuất công ty " + proposal.getCompanyName(),
                "/lecturer/company-proposals",
                "StudentCompanyProposal",
                proposal.getId(),
                Notification.Priority.NORMAL
            );
        }
        
        // Notify admins
        List<User> admins = userRepository.findAll().stream()
            .filter(u -> u.getRole() == User.Role.ADMIN)
            .toList();
        for (User admin : admins) {
            notificationService.createNotification(
                admin,
                Notification.NotificationType.COMPANY_PENDING,
                "📋 Đề xuất công ty mới",
                "Sinh viên " + proposal.getStudent().getUser().getName() + 
                    " đã đề xuất công ty " + proposal.getCompanyName(),
                "/admin/company-proposals",
                "StudentCompanyProposal",
                proposal.getId(),
                Notification.Priority.NORMAL
            );
        }
    }
    
    private String saveFile(MultipartFile file, String prefix) {
        try {
            // Create upload directory if not exists
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                : "";
            String filename = prefix + "_" + UUID.randomUUID().toString() + extension;
            
            // Save file
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            return filePath.toString();
        } catch (IOException e) {
            log.error("Error saving file", e);
            throw new RuntimeException("Lỗi khi lưu file: " + e.getMessage());
        }
    }
}
