/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: ApplicationRunner invoking SeedDataLoader on startup when lms.seed.enabled is true.
 */
package edu.adu.lms.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Triggers {@link SeedDataLoader#loadIfEmpty()} at application startup when seeding is enabled.
 */
@Component
@Order(10)
public class SeedStartupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedStartupRunner.class);

    private final SeedProperties seedProperties;
    private final SeedDataLoader seedDataLoader;

    public SeedStartupRunner(SeedProperties seedProperties, SeedDataLoader seedDataLoader) {
        this.seedProperties = seedProperties;
        this.seedDataLoader = seedDataLoader;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedProperties.isEnabled()) {
            log.debug("Seed loader is disabled (lms.seed.enabled=false).");
            return;
        }
        seedDataLoader.loadIfEmpty();
    }
}
