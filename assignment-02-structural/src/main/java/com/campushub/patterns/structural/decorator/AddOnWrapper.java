package com.campushub.patterns.structural.decorator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.campushub.dto.BookingContracts.PriceLine;

public abstract class AddOnWrapper implements BookingPrice {
	private final BookingPrice wrapped;
	private final PriceLine line;

	protected AddOnWrapper(BookingPrice wrapped, PriceLine line) {
		this.wrapped = wrapped;
		this.line = line;
	}

	@Override
	public BigDecimal total() {
		return wrapped.total().add(line.amount());
	}

	@Override
	public List<PriceLine> addons() {
		List<PriceLine> lines = new ArrayList<>(wrapped.addons());
		lines.add(line);
		return List.copyOf(lines);
	}
}
