/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: ApplicationRunner invoking DemoCredentialSeeder after SeedStartupRunner (OPEN-05).
 */
package edu.adu.lms.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Triggers {@link DemoCredentialSeeder#seedMissingCredentials()} after seed data is loaded.
 */
@Component
@Order(20)
public class DemoCredentialStartupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoCredentialStartupRunner.class);

    private final DemoAuthProperties demoAuthProperties;
    private final DemoCredentialSeeder demoCredentialSeeder;

    public DemoCredentialStartupRunner(
            DemoAuthProperties demoAuthProperties,
            DemoCredentialSeeder demoCredentialSeeder
    ) {
        this.demoAuthProperties = demoAuthProperties;
        this.demoCredentialSeeder = demoCredentialSeeder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!demoAuthProperties.isEnabled()) {
            log.debug("Demo credential seeder is disabled (lms.auth.demo.enabled=false).");
            return;
        }
        demoCredentialSeeder.seedMissingCredentials();
    }
}
