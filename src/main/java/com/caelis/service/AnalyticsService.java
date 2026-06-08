package com.caelis.service;

import com.caelis.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregates raw repository queries into UI-friendly analytics payloads.
 *
 * Each method returns a Map<String, Object> ready to push into Thymeleaf
 * or serialize as JSON for the dashboard's Chart.js charts.
 */
@Service
public class AnalyticsService {

    private final PatientRepository patients;
    private final VisitRepository visits;
    private final ProviderRepository providers;

    public AnalyticsService(PatientRepository patients, VisitRepository visits, ProviderRepository providers) {
        this.patients = patients;
        this.visits = visits;
        this.providers = providers;
    }

    /** Headline KPIs at the top of the dashboard. */
    public Map<String, Object> kpis() {
        long totalPatients = patients.count();
        long totalProviders = providers.count();
        long totalVisits = visits.count();
        long noShows = visits.countByStatusEquals("No-Show");
        long visitsLast30 = visits.countByScheduledAtAfter(LocalDateTime.now().minusDays(30));
        Double avgWait = visits.averageWaitMinutes();

        double noShowRate = totalVisits == 0 ? 0 : (noShows * 100.0 / totalVisits);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalPatients", totalPatients);
        m.put("totalProviders", totalProviders);
        m.put("totalVisits", totalVisits);
        m.put("visitsLast30", visitsLast30);
        m.put("noShowRate", Math.round(noShowRate * 10.0) / 10.0);   // 1 dp
        m.put("avgWaitMinutes", avgWait == null ? 0 : Math.round(avgWait));
        return m;
    }

    public List<Map<String, Object>> topDiagnoses(int limit) {
        return visits.topDiagnoses().stream()
                .limit(limit)
                .map(row -> entry((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> topMedications(int limit) {
        return visits.topMedications().stream()
                .limit(limit)
                .map(row -> entry((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> visitsPerDay(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        return visits.visitsPerDay(since).stream()
                .map(row -> entry(row[0].toString(), ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> statusBreakdown() {
        return visits.countByStatus().stream()
                .map(row -> entry((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> visitsByDepartment() {
        return visits.visitsByDepartment().stream()
                .map(row -> entry((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> patientsByGender() {
        return patients.countByGender().stream()
                .map(row -> entry((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> patientsByAgeBucket() {
        return patients.countByAgeBucket().stream()
                .map(row -> entry((String) row[0], ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }

    /** Average wait time per department (minutes). */
    public List<Map<String, Object>> avgWaitByDepartment() {
        return visits.averageWaitByDepartment().stream()
                .map(row -> entry((String) row[0], Math.round(((Number) row[1]).doubleValue())))
                .collect(Collectors.toList());
    }

    /** No-show rate per department (percent). */
    public List<Map<String, Object>> noShowRateByDepartment() {
        return visits.noShowRateByDepartment().stream()
                .map(row -> entryDouble((String) row[0],
                        Math.round(((Number) row[1]).doubleValue() * 10.0) / 10.0))
                .collect(Collectors.toList());
    }

    private Map<String, Object> entryDouble(String label, double value) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("label", label);
        e.put("value", value);
        return e;
    }

    private Map<String, Object> entry(String label, long value) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("label", label);
        e.put("value", value);
        return e;
    }
}
