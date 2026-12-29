package com.campushub.patterns.creational.factorymethod;

public class ConferenceProduct implements EventProduct {
	@Override
	public String track() {
		return "Talks and panels";
	}
}
