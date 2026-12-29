package com.campushub.patterns.creational.factorymethod;

import com.campushub.domain.Event;
import com.campushub.domain.EventConfig;
import com.campushub.domain.EventType;
import com.campushub.domain.ResourceFamily;

public abstract class EventCreator {
    public abstract EventType type();

    protected abstract EventProduct createProduct();

    public final String previewTrack() {
        return createProduct().track();
    }

    public final Event create(EventConfig config, ResourceFamily resources) {
        // The workflow is shared; subclasses decide which product supplies the track.
        if (config.type() != type()) {
            throw new IllegalArgumentException("An event must use the creator for its type");
        }
        return new Event(config, createProduct().track(), resources);
    }
}
