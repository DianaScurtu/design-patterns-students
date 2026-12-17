package com.campushub;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

@TestConfiguration
class FixedCourseClock {
    @Bean @Primary
    Clock testClock() { return Clock.fixed(Instant.parse("2032-04-04T10:00:00Z"), ZoneOffset.UTC); }
}
