package com.caelis.repository;

import com.caelis.model.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    @Query("SELECT p.gender, COUNT(p) FROM Patient p GROUP BY p.gender")
    List<Object[]> countByGender();

    @Query(value =
        "SELECT CASE " +
        "  WHEN AGE_YEARS < 18 THEN '0-17' " +
        "  WHEN AGE_YEARS BETWEEN 18 AND 29 THEN '18-29' " +
        "  WHEN AGE_YEARS BETWEEN 30 AND 49 THEN '30-49' " +
        "  WHEN AGE_YEARS BETWEEN 50 AND 64 THEN '50-64' " +
        "  ELSE '65+' END AS bucket, COUNT(*) " +
        "FROM (SELECT DATEDIFF('YEAR', date_of_birth, CURRENT_DATE) AS AGE_YEARS FROM patients) " +
        "GROUP BY bucket ORDER BY bucket",
        nativeQuery = true)
    List<Object[]> countByAgeBucket();

    Page<Patient> findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(
            String last, String first, Pageable pageable);

    Page<Patient> findByGender(String gender, Pageable pageable);
}
