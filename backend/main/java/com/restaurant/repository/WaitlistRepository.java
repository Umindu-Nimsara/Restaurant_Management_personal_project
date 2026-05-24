package com.restaurant.repository;

import com.restaurant.model.WaitlistEntry;
import com.restaurant.model.WaitlistStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Waitlist Repository
 *
 * Spring Data MongoDB repository for WaitlistEntry.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface WaitlistRepository extends MongoRepository<WaitlistEntry, String> {

    /**
     * All active waitlist entries (WAITING or NOTIFIED), oldest first.
     * Used to serve customers in fair FIFO order.
     */
    List<WaitlistEntry> findByStatusInOrderByAddedAtAsc(List<WaitlistStatus> activeStatuses);

    /**
     * Active waitlist entries for a specific preferred date.
     */
    @Query("{ 'preferredDate': ?0, 'status': { $in: ?1 } }")
    List<WaitlistEntry> findActiveEntriesForDate(LocalDate preferredDate,
            List<WaitlistStatus> activeStatuses);

    /**
     * All entries in any state for a specific preferred date.
     * Useful for daily waitlist management dashboard.
     */
    List<WaitlistEntry> findByPreferredDateOrderByAddedAtAsc(LocalDate preferredDate);

    /**
     * Find by customer phone (useful to prevent duplicate entries).
     */
    @Query("{ 'phone': ?0, 'status': { $in: ?1 } }")
    List<WaitlistEntry> findActiveEntriesByPhone(String phone,
            List<WaitlistStatus> activeStatuses);

    /**
     * Count of active waitlist entries (for dashboard summary).
     */
    long countByStatus(WaitlistStatus status);

    /**
     * All entries with a specific status.
     */
    List<WaitlistEntry> findByStatusOrderByAddedAtAsc(WaitlistStatus status);
}
