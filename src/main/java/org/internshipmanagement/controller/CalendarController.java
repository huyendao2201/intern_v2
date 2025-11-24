package org.internshipmanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.internshipmanagement.model.*;
import org.internshipmanagement.repository.InternshipPeriodRepository;
import org.internshipmanagement.repository.ReportPeriodRepository;
import org.internshipmanagement.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CalendarController {
    
    private final InternshipPeriodRepository periodRepository;
    private final ReportPeriodRepository reportPeriodRepository;
    private final UserService userService;
    
    @GetMapping("/calendar")
    public String calendar(Model model) {
        log.info("Calendar page accessed - showing under construction message");
        model.addAttribute("message", "Chức năng đang trong quá trình hoàn thiện");
        model.addAttribute("periods", List.of());
        model.addAttribute("reportPeriods", List.of());
        return "calendar";
    }
}
