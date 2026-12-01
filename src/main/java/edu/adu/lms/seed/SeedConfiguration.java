/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring configuration enabling SeedProperties and providing a default system Clock bean.
 */
package edu.adu.lms.seed;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Configures {@link SeedProperties} and registers a default {@link Clock} when none is supplied by tests.
 */
@Configuration
@EnableConfigurationProperties(SeedProperties.class)
public class SeedConfiguration {

    @Bean
    @ConditionalOnMissingBean(Clock.class)
    public Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
