package com.campushub.patterns.creational.factorymethod;

public class WorkshopProduct implements EventProduct {
	@Override
	public String track() {
		return "Hands-on lab";
	}
}
