package com.campushub.repository;

import com.campushub.domain.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ParticipantRepository extends JpaRepository<Participant, Long> {
    List<Participant> findAllByOrderByIdAsc();
}
