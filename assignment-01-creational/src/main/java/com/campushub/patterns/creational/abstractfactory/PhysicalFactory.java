package com.campushub.patterns.creational.abstractfactory;

import org.springframework.stereotype.Component;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;

@Component
public class PhysicalFactory implements ResourceFactory {
	public EventFormat format() {
		return EventFormat.PHYSICAL;
	}

	public ResourceFamily.Venue createVenue() {
		return new ResourceFamily.Venue(format(), "Campus room");
	}

	public ResourceFamily.Attendance createAttendance() {
		return new ResourceFamily.Attendance(format(), "On-site check-in desk");
	}

	public ResourceFamily.Materials createMaterials() {
		return new ResourceFamily.Materials(format(), "Printed welcome pack");
	}
}
