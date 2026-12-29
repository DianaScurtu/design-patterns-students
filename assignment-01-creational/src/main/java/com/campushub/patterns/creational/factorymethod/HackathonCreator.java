package com.campushub.patterns.creational.factorymethod;

import org.springframework.stereotype.Component;

import com.campushub.domain.EventType;

@Component
public class HackathonCreator extends EventCreator {
	@Override
	public EventType type() {
		return EventType.HACKATHON;
	}

	@Override
	protected EventProduct createProduct() {
		return new HackathonProduct();
	}
}
