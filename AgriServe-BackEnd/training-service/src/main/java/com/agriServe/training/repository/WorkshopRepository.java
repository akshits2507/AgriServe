package com.agriServe.training.repository;

import com.agriServe.training.entity.Workshop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    Page<Workshop> findByProgramId(Long programId, Pageable pageable);

    List<Workshop> findByProgramId(Long programId);

    Page<Workshop> findByOfficerId(Long officerId, Pageable pageable);

    boolean existsByProgramIdAndDate(Long programId, LocalDate date);

    boolean existsByProgramIdAndDateAndIdNot(Long programId, LocalDate date, Long excludeId);

    boolean existsByOfficerIdAndDate(Long officerId, LocalDate date);

    boolean existsByOfficerIdAndDateAndIdNot(Long officerId, LocalDate date, Long excludeId);

    List<Workshop> findByStatusInAndDateBefore(
            List<Workshop.WorkshopStatus> statuses, LocalDate date);

    List<Workshop> findByDateAndStatus(LocalDate date, Workshop.WorkshopStatus status);

    @org.springframework.data.jpa.repository.Query(
            "SELECT DISTINCT w.program.id FROM Workshop w " +
            "WHERE w.status = 'COMPLETED' AND w.date = :completedDate")
    List<Long> findDistinctProgramIdsByCompletedDate(
            @org.springframework.data.repository.query.Param("completedDate") LocalDate completedDate);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(
            "UPDATE Workshop w SET w.metricsCalculated = true WHERE w.id IN :ids")
    void markMetricsCalculated(
            @org.springframework.data.repository.query.Param("ids") List<Long> ids);
}
