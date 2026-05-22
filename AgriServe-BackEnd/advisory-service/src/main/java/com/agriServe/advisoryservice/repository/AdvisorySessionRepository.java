package com.agriServe.advisoryservice.repository;

import com.agriServe.advisoryservice.entity.AdvisorySession;
import com.agriServe.advisoryservice.entity.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdvisorySessionRepository extends JpaRepository<AdvisorySession, Long> {

    /**
     * Enforce 1:1 constraint between request and session at service layer.
     */
    boolean existsByRequestId(Long requestId);

    Optional<AdvisorySession> findByRequestId(Long requestId);

    Page<AdvisorySession> findByFarmerId(Long farmerId, Pageable pageable);

    Page<AdvisorySession> findByOfficerId(Long officerId, Pageable pageable);

    Page<AdvisorySession> findByStatus(SessionStatus status, Pageable pageable);

    Page<AdvisorySession> findByFarmerIdAndStatus(Long farmerId, SessionStatus status, Pageable pageable);

    List<AdvisorySession> findByOfficerId(Long officerId);

    /**
     * Returns all sessions — used by internal/report endpoints.
     */
    @Query("SELECT s FROM AdvisorySession s")
    List<AdvisorySession> findAllSessions();

    @Query("SELECT COUNT(s) FROM AdvisorySession s WHERE s.officerId = :officerId")
    Long countByOfficerId(@Param("officerId") Long officerId);

    /**
     * Checks if the officer already has a session within a 1-hour window of the requested time.
     * Excludes CANCELLED sessions.
     */
    @Query("SELECT COUNT(s) > 0 FROM AdvisorySession s WHERE s.officerId = :officerId " +
           "AND s.status != 'CANCELLED' AND s.status != 'RESCHEDULED' " +
           "AND s.sessionDate BETWEEN :windowStart AND :windowEnd")
    boolean existsOfficerSessionInWindow(@Param("officerId") Long officerId,
                                         @Param("windowStart") java.time.LocalDateTime windowStart,
                                         @Param("windowEnd") java.time.LocalDateTime windowEnd);
}
