package com.campushub.service;

import com.campushub.domain.AddOn;
import com.campushub.domain.EventFormat;
import com.campushub.domain.EventStatus;
import com.campushub.exception.CampusException;
import com.campushub.repository.BookingRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class BookingValidation {
    private final BookingRepository bookings;
    private final Clock clock;

    public BookingValidation(BookingRepository bookings, Clock clock) {
        this.bookings = bookings;
        this.clock = clock;
    }

    public void validate(ReservationContext context) {
        var event = context.event();
        var person = context.participant();
        if (event.getStatus() != EventStatus.SCHEDULED || !event.getStartsAt().isAfter(LocalDateTime.now(clock))) {
            throw CampusException.rule(HttpStatus.CONFLICT, "EVENT_CLOSED", "eventId", "This event is closed for booking.");
        }
        if (!person.isEligible()) {
            throw CampusException.rule(HttpStatus.UNPROCESSABLE_ENTITY, "NOT_ELIGIBLE", "participantId",
                    "This participant is not eligible to book.");
        }
        if (bookings.existsByEventIdAndParticipantId(event.getId(), person.getId())) {
            throw CampusException.rule(HttpStatus.CONFLICT, "ALREADY_BOOKED", "participantId",
                    "This participant already holds a reservation.");
        }
        if (bookings.countByEventId(event.getId()) >= event.getCapacity()) {
            throw CampusException.rule(HttpStatus.CONFLICT, "EVENT_FULL", "eventId", "No seats are available.");
        }
        if (event.getFormat() == EventFormat.ONLINE && context.addons().contains(AddOn.CATERING)) {
            throw CampusException.rule(HttpStatus.UNPROCESSABLE_ENTITY, "CATERING_ONSITE_ONLY", "addons",
                    "Catering is available only for on-campus events.");
        }
    }
}
