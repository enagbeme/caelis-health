package com.caelis.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "visits")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Visit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    private Provider provider;

    private LocalDateTime scheduledAt;
    private LocalDateTime arrivedAt;
    private LocalDateTime seenAt;
    private LocalDateTime completedAt;

    private String status;       // "Completed", "No-Show", "Cancelled"
    private String visitType;    // "Office Visit", "Follow-up", "New Patient", "Telehealth"
    private String diagnosis;    // primary diagnosis (free-text, e.g. "Hypertension")
    private String medication;   // primary med prescribed (nullable)

    /** wait time in minutes (arrival → seen); null if no-show / missing data */
    @Transient
    public Integer getWaitMinutes() {
        if (arrivedAt == null || seenAt == null) return null;
        return (int) java.time.Duration.between(arrivedAt, seenAt).toMinutes();
    }
}
