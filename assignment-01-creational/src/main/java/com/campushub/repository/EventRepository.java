package com.campushub.repository;

import com.campushub.domain.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByOrderByIdAsc();
    List<Event> findTop5ByOrderByIdDesc();

    @Query("select count(distinct event.organizer) from Event event")
    long countOrganizers();
}
