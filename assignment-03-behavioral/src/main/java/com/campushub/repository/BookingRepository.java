package com.campushub.repository;

import com.campushub.domain.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findAllByOrderByIdDesc();
    long countByEventId(long eventId);
    boolean existsByEventIdAndParticipantId(long eventId, long participantId);
}
