package com.agriServe.advisoryservice.repository;

import com.agriServe.advisoryservice.entity.SessionFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionFeedbackRepository extends JpaRepository<SessionFeedback, Long> {

    boolean existsBySessionIdAndFarmerId(Long sessionId, Long farmerId);

    Optional<SessionFeedback> findBySessionIdAndFarmerId(Long sessionId, Long farmerId);

    Page<SessionFeedback> findBySessionId(Long sessionId, Pageable pageable);

    Page<SessionFeedback> findByFarmerId(Long farmerId, Pageable pageable);

    List<SessionFeedback> findBySessionId(Long sessionId);

    /**
     * Aggregated feedback summary — used by internal report endpoint.
     */
    @Query("SELECT AVG(f.rating) FROM SessionFeedback f WHERE f.sessionId = :sessionId")
    Double findAverageRatingBySessionId(@Param("sessionId") Long sessionId);

    @Query("SELECT AVG(f.rating) FROM SessionFeedback f")
    Double findOverallAverageRating();

    @Query("SELECT COUNT(f) FROM SessionFeedback f WHERE f.sessionId = :sessionId")
    Long countBySessionId(@Param("sessionId") Long sessionId);

    @Query("SELECT AVG(f.rating) FROM SessionFeedback f JOIN AdvisorySession s ON f.sessionId = s.sessionId WHERE s.officerId = :officerId")
    Double findAverageRatingByOfficerId(@Param("officerId") Long officerId);
}
