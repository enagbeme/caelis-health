package com.caelis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Caelis Health — Clinical Analytics Dashboard.
 *
 * A Spring Boot app that ingests synthetic patient/clinic data and surfaces
 * operational analytics: visit volume, top diagnoses, medication patterns,
 * no-show rates, average wait times, demographics breakdown.
 *
 * Designed to demonstrate the reporting / Reporting-Workbench-style skills
 * that healthcare IT and Epic analyst roles look for.
 */
@SpringBootApplication
public class CaelisApplication {
    public static void main(String[] args) {
        SpringApplication.run(CaelisApplication.class, args);
    }
}
