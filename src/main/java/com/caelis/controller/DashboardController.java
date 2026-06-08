package com.caelis.controller;

import com.caelis.service.AnalyticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final AnalyticsService analytics;

    public DashboardController(AnalyticsService analytics) {
        this.analytics = analytics;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("appName", "Caelis Health");
        model.addAttribute("activeNav", "overview");
        model.addAttribute("kpis", analytics.kpis());
        return "dashboard";
    }
}
