package com.caelis.bootstrap;

import com.caelis.model.*;
import com.caelis.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Seeds realistic synthetic clinical data on app startup.
 *
 * All data is fabricated — no real patients. Designed to demonstrate
 * dashboard analytics without any external dependencies.
 */
@Component
public class DataSeeder {

    private final PatientRepository patients;
    private final ProviderRepository providers;
    private final VisitRepository visits;
    private final Random rng = new Random(42);  // deterministic seed for repeatable demos

    private static final String[] FIRST_NAMES = {
        "Maria","James","Linda","Robert","Patricia","Michael","Jennifer","William","Elizabeth","David",
        "Susan","Joseph","Karen","Thomas","Lisa","Charles","Sarah","Daniel","Margaret","Matthew",
        "Aaliyah","Camila","Derrick","Desiree","Elijah","Olivia","Jamal","Priya","Tomas","Aisha"
    };
    private static final String[] LAST_NAMES = {
        "Smith","Johnson","Williams","Brown","Jones","Garcia","Miller","Davis","Rodriguez","Martinez",
        "Hernandez","Lopez","Gonzalez","Wilson","Anderson","Thomas","Taylor","Moore","Jackson","Martin",
        "Lin","Patel","Nguyen","Kim","Chen","Ali","Khan","Singh","Okonkwo","Mensah"
    };
    private static final String[] CITIES = { "Richmond","Petersburg","Henrico","Glen Allen","Mechanicsville","Chesterfield","Midlothian" };

    private static final String[][] PROVIDERS = {
        {"Dr. Sarah Chen", "Family Medicine", "Primary Care"},
        {"Dr. James Patel", "Family Medicine", "Primary Care"},
        {"Dr. Maria Rodriguez", "Internal Medicine", "Primary Care"},
        {"Dr. David Kim", "Cardiology", "Cardiology Clinic"},
        {"Dr. Olivia Brown", "Cardiology", "Cardiology Clinic"},
        {"Dr. Aisha Khan", "Pediatrics", "Pediatrics"},
        {"Dr. Michael Lin", "Endocrinology", "Endocrinology"},
        {"Dr. Priya Singh", "Dermatology", "Dermatology"},
        {"Dr. Tomas Garcia", "Orthopedics", "Orthopedics"},
        {"Dr. Linda Wilson", "OB/GYN", "Women's Health"},
        {"Dr. Aaron Mensah", "Psychiatry", "Behavioral Health"},
        {"Dr. Karen Anderson", "Family Medicine", "Primary Care"}
    };

    private static final String[] DIAGNOSES = {
        "Hypertension","Type 2 Diabetes","Anxiety","Depression","Asthma","Allergic Rhinitis",
        "Lower Back Pain","Hyperlipidemia","Acute Sinusitis","Migraine","GERD","Osteoarthritis",
        "UTI","Annual Physical","Eczema","Common Cold"
    };
    private static final String[] MEDS = {
        "Lisinopril","Metformin","Atorvastatin","Albuterol","Sertraline","Omeprazole",
        "Amlodipine","Levothyroxine","Ibuprofen","Loratadine","Cetirizine","Amoxicillin"
    };
    private static final String[] STATUSES = { "Completed","Completed","Completed","Completed","Completed","Completed","Completed","No-Show","No-Show","Cancelled" };
    private static final String[] VISIT_TYPES = { "Office Visit","Follow-up","New Patient","Telehealth" };

    public DataSeeder(PatientRepository patients, ProviderRepository providers, VisitRepository visits) {
        this.patients = patients;
        this.providers = providers;
        this.visits = visits;
    }

    @PostConstruct
    public void seed() {
        if (patients.count() > 0) return;  // already seeded

        // --- Providers ---
        List<Provider> providerList = new ArrayList<>();
        for (String[] p : PROVIDERS) {
            providerList.add(providers.save(Provider.builder()
                    .name(p[0]).specialty(p[1]).department(p[2]).build()));
        }

        // --- Patients ---
        List<Patient> patientList = new ArrayList<>();
        for (int i = 0; i < 500; i++) {
            String first = pick(FIRST_NAMES);
            String last = pick(LAST_NAMES);
            int age = 1 + rng.nextInt(89);
            LocalDate dob = LocalDate.now().minusYears(age).minusDays(rng.nextInt(365));
            String gender = rng.nextDouble() < 0.51 ? "Female" : (rng.nextDouble() < 0.97 ? "Male" : "Other");
            patientList.add(patients.save(Patient.builder()
                    .firstName(first).lastName(last)
                    .dateOfBirth(dob).gender(gender)
                    .city(pick(CITIES)).state("VA").build()));
        }

        // --- Visits: ~2000 over the last 180 days ---
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < 2000; i++) {
            Patient patient = patientList.get(rng.nextInt(patientList.size()));
            Provider provider = providerList.get(rng.nextInt(providerList.size()));

            LocalDateTime scheduled = now
                    .minusDays(rng.nextInt(180))
                    .withHour(8 + rng.nextInt(9))   // 8 AM - 4 PM
                    .withMinute(rng.nextInt(4) * 15)
                    .withSecond(0).withNano(0);

            String status = pick(STATUSES);
            LocalDateTime arrived = null, seen = null, completed = null;

            if (!"No-Show".equals(status) && !"Cancelled".equals(status)) {
                int arrivalOffset = -10 + rng.nextInt(20);   // arrived -10 to +10 min vs scheduled
                arrived = scheduled.plusMinutes(arrivalOffset);
                seen = arrived.plusMinutes(5 + rng.nextInt(40));   // 5-45 min wait
                completed = seen.plusMinutes(10 + rng.nextInt(40));
            }

            visits.save(Visit.builder()
                    .patient(patient)
                    .provider(provider)
                    .scheduledAt(scheduled)
                    .arrivedAt(arrived)
                    .seenAt(seen)
                    .completedAt(completed)
                    .status(status)
                    .visitType(pick(VISIT_TYPES))
                    .diagnosis(pick(DIAGNOSES))
                    .medication(rng.nextDouble() < 0.65 ? pick(MEDS) : null)
                    .build());
        }

        System.out.println("✅ Seeded " + patients.count() + " patients, "
                + providers.count() + " providers, " + visits.count() + " visits.");
    }

    private <T> T pick(T[] arr) { return arr[rng.nextInt(arr.length)]; }
}
