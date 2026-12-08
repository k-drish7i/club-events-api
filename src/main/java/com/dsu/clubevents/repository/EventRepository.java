package com.dsu.clubevents.repository;

import com.dsu.clubevents.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByMaxSeatsGreaterThanEqual(int minSeats);
}