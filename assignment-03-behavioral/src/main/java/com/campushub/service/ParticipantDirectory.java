package com.campushub.service;

import com.campushub.domain.Participant;
import com.campushub.dto.BookingContracts.ParticipantView;
import com.campushub.dto.BookingContracts.RegisterParticipant;
import com.campushub.exception.CampusException;
import com.campushub.repository.ParticipantRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class ParticipantDirectory {
    private final ParticipantRepository participants;

    public ParticipantDirectory(ParticipantRepository participants) { this.participants = participants; }

    @Transactional(readOnly = true)
    public List<ParticipantView> list() {
        return participants.findAllByOrderByIdAsc().stream().map(ParticipantView::of).toList();
    }

    @Transactional
    public ParticipantView register(RegisterParticipant request) {
        String email = request.email().strip().toLowerCase(Locale.ROOT);
        try {
            return ParticipantView.of(participants.saveAndFlush(new Participant(request.name().strip(),
                    email, request.phone(), request.category(), true)));
        } catch (DataIntegrityViolationException error) {
            throw CampusException.rule(HttpStatus.CONFLICT, "EMAIL_IN_USE", "email",
                    "A participant is already registered with this email.");
        }
    }
}
