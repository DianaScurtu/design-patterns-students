package com.campushub.patterns.behavioral.strategy;

import com.campushub.domain.ParticipantCategory;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface PricingStrategy {
    String code();
    int priority();
    boolean appliesTo(Context context);
    BigDecimal price(BigDecimal publishedBase);

    record Context(ParticipantCategory category, LocalDate bookedOn, LocalDate eventDay) {}
}
