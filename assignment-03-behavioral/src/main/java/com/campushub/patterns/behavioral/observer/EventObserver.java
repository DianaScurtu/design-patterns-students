package com.campushub.patterns.behavioral.observer;

@FunctionalInterface
public interface EventObserver {
    void onChange(EventChange change);
}
