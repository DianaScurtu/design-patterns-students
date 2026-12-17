package com.campushub.service;

import com.campushub.repository.BookingRepository;
import com.campushub.repository.ParticipantRepository;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@Order(10)
class ReservationMetrics implements DashboardContributor {
    private final BookingRepository bookings;
    private final ParticipantRepository participants;

    ReservationMetrics(BookingRepository bookings, ParticipantRepository participants) {
        this.bookings = bookings;
        this.participants = participants;
    }

    public List<Metric> metrics() {
        return List.of(new Metric("Reservations", bookings.count()), new Metric("Participants", participants.count()));
    }
}
