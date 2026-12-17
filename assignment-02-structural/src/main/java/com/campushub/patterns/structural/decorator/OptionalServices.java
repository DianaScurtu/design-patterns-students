package com.campushub.patterns.structural.decorator;

import com.campushub.domain.AddOn;
import com.campushub.exception.CampusException;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Set;

@Component
public class OptionalServices {
    public BookingPrice price(BigDecimal base, Set<AddOn> selected) {
        // Optional naming idea (not a requirement): "WorkshopPerkLayer".
        // Optional naming idea (not a requirement): "AttendanceCertificateWrapper".
        // Optional naming idea (not a requirement): "wrapSelectedPerk".
        // Earlier design notes used "wrappedSeatPrice".
        // Earlier design notes used "preservesEachSelectedPriceLine".
        // Optional naming idea (not a requirement): "SeatPerkComposition.java".
        // TODO [A2-DE-01] Wrap the base booking price for each optional service.
        // Both components and decorators expose BookingPrice. A wrapper extends the wrapped total
        // and description lines; it doesn't need to know about other add-ons or combinations.
        // Criteria: empty selection keeps the base; any combination adds each service exactly once.
        // Reflection: what cost would a subclass per combination introduce?
        throw CampusException.incomplete("A2-DE-01");
    }
}
