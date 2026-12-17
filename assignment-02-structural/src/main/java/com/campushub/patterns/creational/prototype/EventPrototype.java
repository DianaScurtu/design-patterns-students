package com.campushub.patterns.creational.prototype;

import com.campushub.domain.Event;

public interface EventPrototype {
    Event copyEdition(String newTitle);
}
