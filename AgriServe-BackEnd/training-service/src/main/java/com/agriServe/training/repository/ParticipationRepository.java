package com.agriServe.training.repository;

import com.agriServe.training.entity.Participation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    boolean existsByWorkshopIdAndFarmerId(Long workshopId, Long farmerId);

    Optional<Participation> findByWorkshopIdAndFarmerId(Long workshopId, Long farmerId);

    Page<Participation> findByWorkshopIdAndFarmerId(Long workshopId, Long farmerId, Pageable pageable);

    Page<Participation> findByWorkshopId(Long workshopId, Pageable pageable);

    Page<Participation> findByFarmerId(Long farmerId, Pageable pageable);

    List<Participation> findByWorkshopIdAndAttendanceStatus(
            Long workshopId, Participation.AttendanceStatus attendanceStatus);

    @Query("SELECT p FROM Participation p JOIN FETCH p.workshop WHERE p.id = :id")
    Optional<Participation> findByIdWithWorkshop(@Param("id") Long id);

    @Query("SELECT COUNT(DISTINCT p.farmerId) FROM Participation p " +
           "JOIN p.workshop w WHERE w.program.id = :programId")
    long countDistinctFarmersByProgramId(@Param("programId") Long programId);
}
