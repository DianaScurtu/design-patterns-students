package com.campushub.repository;

import com.campushub.domain.AgendaEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AgendaRepository extends JpaRepository<AgendaEntry, Long> {
    List<AgendaEntry> findByEventIdOrderByIdAsc(long eventId);
}
