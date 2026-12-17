package com.campushub.patterns.behavioral.chain;

import com.campushub.service.ReservationContext;

@FunctionalInterface
public interface ReservationCheck {
    /** Return normally to pass; a domain rejection stops the next handler from running. */
    void check(ReservationContext context);

}
