package com.campushub.patterns.structural.decorator;

import com.campushub.domain.AddOn;
import com.campushub.dto.BookingContracts.PriceLine;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Set;

@Component
public class OptionalServices {
    public BookingPrice price(BigDecimal base, Set<AddOn> selected) {
        BookingPrice result = new BaseBookingPrice(base);
        // The switch chooses a wrapper; price and description still delegate layer by layer.
        for (AddOn addOn : AddOn.values()) {
            if (!selected.contains(addOn)) continue;
            result = switch (addOn) {
                case CERTIFICATE -> new Certificate(result);
                case CATERING -> new Catering(result);
                case MATERIALS -> new PrintedMaterials(result);
            };
        }
        return result;
    }
}

final class Certificate extends AddOnDecorator {
    Certificate(BookingPrice base) {
        super(base, new PriceLine(AddOn.CERTIFICATE.label(), new BigDecimal("5.00")));
    }
}

final class Catering extends AddOnDecorator {
    Catering(BookingPrice base) {
        super(base, new PriceLine(AddOn.CATERING.label(), new BigDecimal("10.00")));
    }
}

final class PrintedMaterials extends AddOnDecorator {
    PrintedMaterials(BookingPrice base) {
        super(base, new PriceLine(AddOn.MATERIALS.label(), new BigDecimal("3.00")));
    }
}
