package com.campushub.patterns.structural.adapter;

import org.springframework.stereotype.Component;
import java.util.Objects;

@Component
public class SimulatedSmsProvider {
    public long push(String cellNumber, String message) {
        return Integer.toUnsignedLong(Objects.hash(cellNumber, message));
    }
}
