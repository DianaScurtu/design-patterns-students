package com.campushub.patterns.structural.decorator;

import com.campushub.dto.BookingContracts.PriceLine;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

abstract class AddOnDecorator implements BookingPrice {
    private final BookingPrice wrapped;
    private final PriceLine line;

    protected AddOnDecorator(BookingPrice wrapped, PriceLine line) {
        this.wrapped = wrapped;
        this.line = line;
    }

    @Override
    public BigDecimal total() { return wrapped.total().add(line.amount()); }

    @Override
    public List<PriceLine> addons() {
        var lines = new ArrayList<>(wrapped.addons());
        lines.add(line);
        return List.copyOf(lines);
    }
}
