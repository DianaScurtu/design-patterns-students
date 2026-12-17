package com.campushub.patterns.structural.decorator;

import com.campushub.dto.BookingContracts.PriceLine;
import java.math.BigDecimal;
import java.util.List;

public interface BookingPrice {
    BigDecimal total();
    List<PriceLine> addons();
}
