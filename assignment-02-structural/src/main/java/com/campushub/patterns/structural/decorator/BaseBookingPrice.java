package com.campushub.patterns.structural.decorator;

import com.campushub.dto.BookingContracts.PriceLine;
import java.math.BigDecimal;
import java.util.List;

record BaseBookingPrice(BigDecimal total) implements BookingPrice {
    @Override
    public List<PriceLine> addons() { return List.of(); }
}
