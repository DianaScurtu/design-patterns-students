package com.campushub.config;

import com.campushub.domain.AddOn;
import com.campushub.domain.AgendaEntry;
import com.campushub.domain.Booking;
import com.campushub.domain.Channel;
import com.campushub.domain.Event;
import com.campushub.domain.Notification;
import com.campushub.domain.Participant;
import com.campushub.domain.ParticipantCategory;
import com.campushub.repository.AgendaRepository;
import com.campushub.repository.BookingRepository;
import com.campushub.repository.EventRepository;
import com.campushub.repository.NotificationRepository;
import com.campushub.repository.ParticipantRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Component
@Order(2)
class DemoReservations implements ApplicationRunner {
    private final EventRepository events;
    private final ParticipantRepository participants;
    private final BookingRepository bookings;
    private final AgendaRepository agendas;
    private final NotificationRepository notifications;

    DemoReservations(EventRepository events, ParticipantRepository participants, BookingRepository bookings,
                     AgendaRepository agendas, NotificationRepository notifications) {
        this.events = events;
        this.participants = participants;
        this.bookings = bookings;
        this.agendas = agendas;
        this.notifications = notifications;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (participants.count() > 0) return;
        var editions = events.findAllByOrderByIdAsc();
        Participant mina = participants.save(new Participant("Mina Shah", "mina@example.test",
                "+15550100001", ParticipantCategory.STUDENT, true));
        Participant ellis = participants.save(new Participant("Ellis Carter", "ellis@example.test",
                "+15550100002", ParticipantCategory.STAFF, true));
        participants.save(new Participant("Noor Rivera", "noor@example.test",
                "+15550100003", ParticipantCategory.GUEST, true));
        participants.save(new Participant("Robin Ionescu", "robin@example.test",
                "+15550100004", ParticipantCategory.STUDENT, false));

        var bookedAt = Instant.parse("2032-04-04T10:00:00Z");
        bookings.save(new Booking(editions.get(1), mina, Set.of(AddOn.CERTIFICATE), new BigDecimal("105.00"),
                Channel.EMAIL, bookedAt, "mail-demo-edition"));
        bookings.save(new Booking(editions.get(3), ellis, Set.of(), new BigDecimal("12.00"),
                Channel.SMS, bookedAt, "sms-demo-lab"));
        notifications.save(new Notification(editions.get(1).getId(), mina.getName(), Channel.EMAIL,
                "Reservation confirmed", "Your conference seat is reserved.", "mail-demo-edition", bookedAt));
        notifications.save(new Notification(editions.get(3).getId(), ellis.getName(), Channel.SMS,
                "Reservation confirmed", "Your research lab seat is reserved.", "sms-demo-lab", bookedAt));

        Event conference = editions.get(1);
        AgendaEntry morning = item(conference, null, "Morning sessions", "Talks and community introductions", null);
        item(conference, morning.getId(), "Welcome keynote", "Opening talk", 45);
        AgendaEntry track = item(conference, morning.getId(), "Architecture track", "Parallel-track program block", null);
        item(conference, track.getId(), "Design constraints", "Architecture case study", 35);
        item(conference, track.getId(), "Live review", "Review the case study with the speaker", 25);
        item(conference, null, "Engineering panel", "Questions with the panel", 30);
        item(editions.getFirst(), null, "Practice lab", "Build an event creator", 60);
    }

    private AgendaEntry item(Event event, Long parentId, String title, String description, Integer minutes) {
        return agendas.save(new AgendaEntry(event.getId(), parentId, title, description, minutes));
    }
}
