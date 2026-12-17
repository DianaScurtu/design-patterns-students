package com.campushub.patterns.creational.abstractfactory;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;
import org.springframework.stereotype.Component;

@Component
class OnlineResources implements ResourceFactory {
    public EventFormat format() { return EventFormat.ONLINE; }
    public ResourceFamily.Venue createVenue() { return new ResourceFamily.Venue(format(), "Virtual meeting room"); }
    public ResourceFamily.Attendance createAttendance() {
        return new ResourceFamily.Attendance(format(), "Online check-in");
    }
    public ResourceFamily.Materials createMaterials() {
        return new ResourceFamily.Materials(format(), "Digital materials");
    }
}
