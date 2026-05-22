package com.agriServe.training.repository;

import com.agriServe.training.entity.TrainingProgram;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TrainingProgramRepository extends JpaRepository<TrainingProgram, Long> {

    Page<TrainingProgram> findByStatus(TrainingProgram.ProgramStatus status, Pageable pageable);

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long excludeId);

    // Check if any program overlaps with the given date range
    // Overlap occurs when: existingStart <= newEnd AND existingEnd >= newStart
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM TrainingProgram p " +
           "WHERE p.startDate <= :endDate AND p.endDate >= :startDate")
    boolean existsOverlappingProgram(@Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);

    // Check if any program (excluding the given ID) overlaps with the date range
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM TrainingProgram p " +
           "WHERE p.startDate <= :endDate AND p.endDate >= :startDate AND p.id <> :excludeId")
    boolean existsOverlappingProgramExcludingId(@Param("startDate") LocalDate startDate,
                                                  @Param("endDate") LocalDate endDate,
                                                  @Param("excludeId") Long excludeId);

    // Find all programs that overlap with the given date range
    @Query("SELECT p FROM TrainingProgram p " +
           "WHERE p.startDate <= :endDate AND p.endDate >= :startDate")
    List<TrainingProgram> findOverlappingPrograms(@Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    // Find all programs (excluding the given ID) that overlap with the date range
    @Query("SELECT p FROM TrainingProgram p " +
           "WHERE p.startDate <= :endDate AND p.endDate >= :startDate AND p.id <> :excludeId")
    List<TrainingProgram> findOverlappingProgramsExcludingId(@Param("startDate") LocalDate startDate,
                                                               @Param("endDate") LocalDate endDate,
                                                               @Param("excludeId") Long excludeId);

    List<TrainingProgram> findByStartDateLessThanEqualAndStatus(LocalDate date, TrainingProgram.ProgramStatus status);

    List<TrainingProgram> findByEndDateBeforeAndStatusNot(LocalDate date, TrainingProgram.ProgramStatus status);
}
