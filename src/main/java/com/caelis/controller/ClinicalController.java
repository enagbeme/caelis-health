package com.caelis.controller;

import com.caelis.service.AnalyticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ClinicalController {

    private final AnalyticsService analytics;

    public ClinicalController(AnalyticsService analytics) {
        this.analytics = analytics;
    }

    @GetMapping("/clinical")
    public String clinicalPage(Model model) {
        model.addAttribute("appName", "Caelis Health");
        model.addAttribute("activeNav", "clinical");
        model.addAttribute("diagnoses", analytics.topDiagnoses(15));
        model.addAttribute("medications", analytics.topMedications(15));
        model.addAttribute("byDept", analytics.visitsByDepartment());
        return "clinical";
    }
}
