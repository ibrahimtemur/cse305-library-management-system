/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: ApplicationRunner invoking SeedDataLoader on startup when lms.seed.enabled is true.
 */
package edu.adu.lms.seed;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Triggers {@link SeedDataLoader#loadIfEmpty()} at application startup when seeding is enabled.
 */
@Component
public class SeedStartupRunner implements ApplicationRunner {

    private final SeedProperties seedProperties;
    private final SeedDataLoader seedDataLoader;

    public SeedStartupRunner(SeedProperties seedProperties, SeedDataLoader seedDataLoader) {
        this.seedProperties = seedProperties;
        this.seedDataLoader = seedDataLoader;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedProperties.isEnabled()) {
            return;
        }
        seedDataLoader.loadIfEmpty();
    }
}
