package com.campushub.patterns.creational.abstractfactory;

import com.campushub.domain.EventFormat;
import com.campushub.domain.ResourceFamily;

public interface ResourceFactory {
    EventFormat format();

    ResourceFamily.Venue createVenue();

    ResourceFamily.Attendance createAttendance();

    ResourceFamily.Materials createMaterials();

    default ResourceFamily createFamily() {
        return new ResourceFamily(createVenue(), createAttendance(), createMaterials());
    }
}
