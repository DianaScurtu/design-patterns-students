package com.campushub.patterns.creational.factorymethod;

import org.springframework.stereotype.Component;

import com.campushub.domain.EventType;

@Component
public class ConferenceCreator extends EventCreator {
	@Override
	public EventType type() {
		return EventType.CONFERENCE;
	}

	@Override
	protected EventProduct createProduct() {
		return new ConferenceProduct();
	}
}
