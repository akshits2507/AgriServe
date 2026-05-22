package com.agriServe.training.repository;

import com.agriServe.training.entity.WorkshopFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkshopFeedbackRepository extends JpaRepository<WorkshopFeedback, Long> {

    boolean existsByWorkshopIdAndFarmerId(Long workshopId, Long farmerId);

    Optional<WorkshopFeedback> findByWorkshopIdAndFarmerId(Long workshopId, Long farmerId);

    Page<WorkshopFeedback> findByWorkshopId(Long workshopId, Pageable pageable);

    Page<WorkshopFeedback> findByWorkshopIdAndFarmerId(Long workshopId, Long farmerId, Pageable pageable);

    Page<WorkshopFeedback> findByFarmerId(Long farmerId, Pageable pageable);

    @Query("SELECT AVG(f.rating) FROM WorkshopFeedback f WHERE f.workshop.id = :workshopId")
    Double findAvgRatingByWorkshopId(@Param("workshopId") Long workshopId);

    @Query("SELECT COUNT(f) FROM WorkshopFeedback f WHERE f.workshop.id = :workshopId")
    long countByWorkshopId(@Param("workshopId") Long workshopId);

    @Query("SELECT AVG(f.rating) FROM WorkshopFeedback f " +
           "JOIN f.workshop w WHERE w.officerId = :officerId")
    Double findAvgRatingByOfficerId(@Param("officerId") Long officerId);

    @Query("SELECT COUNT(w) FROM Workshop w WHERE w.officerId = :officerId")
    Long countWorkshopsByOfficerId(@Param("officerId") Long officerId);
}
