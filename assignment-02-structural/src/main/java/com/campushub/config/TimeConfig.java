package com.campushub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.Clock;

@Configuration
class TimeConfig {
    @Bean
    Clock campusClock() { return Clock.systemUTC(); }
}
