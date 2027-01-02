package com.campushub.patterns.structural.decorator;

import com.campushub.domain.AddOn;
import com.campushub.dto.BookingContracts.PriceLine;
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
        // Both components and decorators expose BookingPrice. A wrapper extends the
        // wrapped total
        // and description lines; it doesn't need to know about other add-ons or
        // combinations.
        // Criteria: empty selection keeps the base; any combination adds each service
        // exactly once.
        // Reflection: what cost would a subclass per combination introduce?
        BookingPrice wrapped = new BaseBookingPrice(base);
        for (AddOn addon : selected.stream().distinct().sorted().toList()) {
            wrapped = switch (addon) {
                case CERTIFICATE -> new CertificateWrapper(wrapped);
                case CATERING -> new CateringWrapper(wrapped);
                case MATERIALS -> new MaterialsWrapper(wrapped);
                default -> throw CampusException.invalid("A2-DE-01", "Unknown add-on: " + addon);
            };
        }
        return wrapped;
    }
}

final class CertificateWrapper extends AddOnWrapper {
    protected CertificateWrapper(BookingPrice wrapped) {
        super(wrapped, new PriceLine("Certificate", new BigDecimal("5.00")));
    }
}

final class CateringWrapper extends AddOnWrapper {
    protected CateringWrapper(BookingPrice wrapped) {
        super(wrapped, new PriceLine("Catering", new BigDecimal("10.00")));
    }
}

final class MaterialsWrapper extends AddOnWrapper {
    protected MaterialsWrapper(BookingPrice wrapped) {
        super(wrapped, new PriceLine("Printed materials", new BigDecimal("3.00")));
    }
}