package com.caelis.controller;

import com.caelis.model.Patient;
import com.caelis.repository.PatientRepository;
import com.caelis.service.AnalyticsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PatientController {

    private final PatientRepository patients;
    private final AnalyticsService analytics;

    public PatientController(PatientRepository patients, AnalyticsService analytics) {
        this.patients = patients;
        this.analytics = analytics;
    }

    @GetMapping("/patients")
    public String patientsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String q,
            Model model) {

        var pageable = PageRequest.of(page, size, Sort.by("lastName").ascending());

        Page<Patient> result;
        if (q != null && !q.isBlank()) {
            result = patients.findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(q, q, pageable);
        } else if (gender != null && !gender.isBlank()) {
            result = patients.findByGender(gender, pageable);
        } else {
            result = patients.findAll(pageable);
        }

        model.addAttribute("appName", "Caelis Health");
        model.addAttribute("activeNav", "patients");
        model.addAttribute("patients", result.getContent());
        model.addAttribute("page", result);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("totalElements", result.getTotalElements());
        model.addAttribute("gender", gender);
        model.addAttribute("q", q);
        model.addAttribute("byGender", analytics.patientsByGender());
        model.addAttribute("byAge", analytics.patientsByAgeBucket());
        return "patients";
    }
}
