package com.campushub.repository;

import com.campushub.domain.Channel;
import com.campushub.domain.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByEventIdOrderByIdAsc(long eventId);
    Optional<Subscription> findByEventIdAndParticipantIdAndChannel(long eventId, long participantId, Channel channel);
}
