package com.campushub.patterns.creational.abstractfactory.resource_families;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;
import com.campushub.patterns.creational.abstractfactory.ResourceFactory;
import org.springframework.stereotype.Component;

@Component
public class OnlineResourceFamily implements ResourceFactory {
    @Override
    public EventFormat format() {
        return EventFormat.ONLINE;
    }

    @Override
    public ResourceFamily.Venue createVenue() {
        return new ResourceFamily.Venue(format(), "Virtual meeting room");
    }

    @Override
    public ResourceFamily.Attendance createAttendance() {
        return new ResourceFamily.Attendance(format(), "Online check-in");
    }

    @Override
    public ResourceFamily.Materials createMaterials() {
        return new ResourceFamily.Materials(format(), "Digital materials");
    }
}
