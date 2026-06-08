package com.caelis.repository;

import com.caelis.model.Visit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    /** Top diagnoses by visit count. */
    @Query("SELECT v.diagnosis, COUNT(v) FROM Visit v WHERE v.diagnosis IS NOT NULL " +
           "GROUP BY v.diagnosis ORDER BY COUNT(v) DESC")
    List<Object[]> topDiagnoses();

    /** Top medications prescribed (excluding null/empty). */
    @Query("SELECT v.medication, COUNT(v) FROM Visit v WHERE v.medication IS NOT NULL AND v.medication <> '' " +
           "GROUP BY v.medication ORDER BY COUNT(v) DESC")
    List<Object[]> topMedications();

    /** Visit status breakdown (Completed / No-Show / Cancelled). */
    @Query("SELECT v.status, COUNT(v) FROM Visit v GROUP BY v.status")
    List<Object[]> countByStatus();

    /** Visits per day for the past N days. */
    @Query(value =
        "SELECT CAST(scheduled_at AS DATE) AS visit_date, COUNT(*) " +
        "FROM visits WHERE scheduled_at >= :since " +
        "GROUP BY CAST(scheduled_at AS DATE) ORDER BY visit_date",
        nativeQuery = true)
    List<Object[]> visitsPerDay(@Param("since") LocalDateTime since);

    /** Average wait time in minutes (arrived → seen). */
    @Query(value =
        "SELECT AVG(DATEDIFF('MINUTE', arrived_at, seen_at)) " +
        "FROM visits WHERE arrived_at IS NOT NULL AND seen_at IS NOT NULL",
        nativeQuery = true)
    Double averageWaitMinutes();

    /** Average wait by department. */
    @Query(value =
        "SELECT pr.department, AVG(DATEDIFF('MINUTE', v.arrived_at, v.seen_at)) " +
        "FROM visits v JOIN providers pr ON v.provider_id = pr.id " +
        "WHERE v.arrived_at IS NOT NULL AND v.seen_at IS NOT NULL " +
        "GROUP BY pr.department ORDER BY 2 DESC",
        nativeQuery = true)
    List<Object[]> averageWaitByDepartment();

    /** No-show rate by department. */
    @Query(value =
        "SELECT pr.department, " +
        "  SUM(CASE WHEN v.status = 'No-Show' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS no_show_rate " +
        "FROM visits v JOIN providers pr ON v.provider_id = pr.id " +
        "GROUP BY pr.department ORDER BY no_show_rate DESC",
        nativeQuery = true)
    List<Object[]> noShowRateByDepartment();

    /** Department-level visit volume. */
    @Query("SELECT v.provider.department, COUNT(v) FROM Visit v " +
           "GROUP BY v.provider.department ORDER BY COUNT(v) DESC")
    List<Object[]> visitsByDepartment();

    long countByStatusEquals(String status);
    long countByScheduledAtAfter(LocalDateTime since);

    /** Paginated visits with optional status filter, with patient + provider eagerly fetched. */
    @Query(
        value = "SELECT v FROM Visit v JOIN FETCH v.patient JOIN FETCH v.provider WHERE v.status = :status",
        countQuery = "SELECT COUNT(v) FROM Visit v WHERE v.status = :status"
    )
    Page<Visit> findByStatusWithRefs(@Param("status") String status, Pageable pageable);

    /** Paginated visits (no filter) with patient + provider eagerly fetched. */
    @Query(
        value = "SELECT v FROM Visit v JOIN FETCH v.patient JOIN FETCH v.provider",
        countQuery = "SELECT COUNT(v) FROM Visit v"
    )
    Page<Visit> findAllWithRefs(Pageable pageable);
}
