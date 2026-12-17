package com.campushub.service;

import com.campushub.domain.AddOn;
import com.campushub.domain.Event;
import com.campushub.domain.Participant;
import java.util.Set;

public record ReservationContext(Event event, Participant participant, Set<AddOn> addons) {}
