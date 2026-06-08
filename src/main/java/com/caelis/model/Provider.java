package com.caelis.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "providers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Provider {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;          // "Dr. Sarah Chen"
    private String specialty;     // "Family Medicine", "Cardiology", ...
    private String department;    // "Primary Care", "Cardiology Clinic"
}
