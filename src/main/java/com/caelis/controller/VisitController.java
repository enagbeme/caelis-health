package com.caelis.controller;

import com.caelis.model.Visit;
import com.caelis.repository.VisitRepository;
import com.caelis.service.AnalyticsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class VisitController {

    private final VisitRepository visits;
    private final AnalyticsService analytics;

    public VisitController(VisitRepository visits, AnalyticsService analytics) {
        this.visits = visits;
        this.analytics = analytics;
    }

    @GetMapping("/visits")
    public String visitsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            Model model) {

        var pageable = PageRequest.of(page, size, Sort.by("scheduledAt").descending());

        Page<Visit> result;
        if (status != null && !status.isBlank()) {
            result = visits.findByStatusWithRefs(status, pageable);
        } else {
            result = visits.findAllWithRefs(pageable);
        }

        model.addAttribute("appName", "Caelis Health");
        model.addAttribute("activeNav", "visits");
        model.addAttribute("visits", result.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalElements", result.getTotalElements());
        model.addAttribute("status", status);
        model.addAttribute("avgWaitByDept", analytics.avgWaitByDepartment());
        model.addAttribute("noShowByDept", analytics.noShowRateByDepartment());
        return "visits";
    }
}
