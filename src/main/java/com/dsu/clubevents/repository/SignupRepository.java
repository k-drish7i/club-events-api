package com.dsu.clubevents.repository;

import com.dsu.clubevents.domain.Signup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SignupRepository extends JpaRepository<Signup, Long> {

    // Prevents N+1 queries when fetching signups with their event and owner
    @Query("SELECT s FROM Signup s JOIN FETCH s.event JOIN FETCH s.owner WHERE s.event.id = :eventId")
    List<Signup> findByEventIdWithDetails(@Param("eventId") Long eventId);

    @Query("SELECT s FROM Signup s JOIN FETCH s.event JOIN FETCH s.owner WHERE s.owner.id = :ownerId")
    List<Signup> findByOwnerIdWithDetails(@Param("ownerId") Long ownerId);

    @Query("SELECT s FROM Signup s JOIN FETCH s.event JOIN FETCH s.owner WHERE s.id = :id")
    Optional<Signup> findByIdWithDetails(@Param("id") Long id);

    // Used for P5: cannot delete an event that still has signups (409)
    boolean existsByEventId(Long eventId);

    // Used for Rule A: same user cannot sign up twice for the same event (409)
    boolean existsByEventIdAndOwnerId(Long eventId, Long ownerId);

    // Used for Rule B (C1): total seats already taken in this event
    @Query("SELECT COALESCE(SUM(1 + s.guests), 0) FROM Signup s WHERE s.event.id = :eventId")
    int countSeatsUsedByEventId(@Param("eventId") Long eventId);

    // Used for Rule B (C5): total seats taken excluding the signup being updated (Professor's feedback #1!)
    @Query("SELECT COALESCE(SUM(1 + s.guests), 0) FROM Signup s WHERE s.event.id = :eventId AND s.id <> :excludeSignupId")
    int countSeatsUsedByEventIdExcluding(@Param("eventId") Long eventId, @Param("excludeSignupId") Long excludeSignupId);
}