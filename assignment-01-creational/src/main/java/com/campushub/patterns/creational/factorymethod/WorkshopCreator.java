package com.campushub.patterns.creational.factorymethod;

import org.springframework.stereotype.Component;

import com.campushub.domain.EventType;

@Component
public class WorkshopCreator extends EventCreator {
	@Override
	public EventType type() {
		return EventType.WORKSHOP;
	}

	@Override
	protected EventProduct createProduct() {
		return new WorkshopProduct();
	}
}
