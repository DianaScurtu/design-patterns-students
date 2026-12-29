package com.campushub.patterns.creational.factorymethod;

public class HackathonProduct implements EventProduct {
	@Override
	public String track() {
		return "Team challenge";
	}
}
