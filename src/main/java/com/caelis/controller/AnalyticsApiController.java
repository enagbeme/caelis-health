package com.caelis.controller;

import com.caelis.service.AnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API the dashboard's Chart.js charts fetch from.
 */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsApiController {

    private final AnalyticsService analytics;

    public AnalyticsApiController(AnalyticsService analytics) {
        this.analytics = analytics;
    }

    @GetMapping("/kpis")
    public Map<String, Object> kpis() { return analytics.kpis(); }

    @GetMapping("/top-diagnoses")
    public List<Map<String, Object>> topDiagnoses(@RequestParam(defaultValue = "10") int limit) {
        return analytics.topDiagnoses(limit);
    }

    @GetMapping("/top-medications")
    public List<Map<String, Object>> topMedications(@RequestParam(defaultValue = "8") int limit) {
        return analytics.topMedications(limit);
    }

    @GetMapping("/visits-per-day")
    public List<Map<String, Object>> visitsPerDay(@RequestParam(defaultValue = "30") int days) {
        return analytics.visitsPerDay(days);
    }

    @GetMapping("/status-breakdown")
    public List<Map<String, Object>> statusBreakdown() { return analytics.statusBreakdown(); }

    @GetMapping("/visits-by-department")
    public List<Map<String, Object>> visitsByDepartment() { return analytics.visitsByDepartment(); }

    @GetMapping("/patients-by-gender")
    public List<Map<String, Object>> patientsByGender() { return analytics.patientsByGender(); }

    @GetMapping("/patients-by-age")
    public List<Map<String, Object>> patientsByAge() { return analytics.patientsByAgeBucket(); }

    @GetMapping("/avg-wait-by-department")
    public List<Map<String, Object>> avgWaitByDept() { return analytics.avgWaitByDepartment(); }

    @GetMapping("/noshow-rate-by-department")
    public List<Map<String, Object>> noShowRateByDept() { return analytics.noShowRateByDepartment(); }
}
