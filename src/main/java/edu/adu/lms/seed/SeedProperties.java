/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Externalized configuration properties for the Seed v2 startup loader.
 */
package edu.adu.lms.seed;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties controlling Seed v2 startup loading ({@code lms.seed.*}).
 */
@ConfigurationProperties(prefix = "lms.seed")
public class SeedProperties {

    private boolean enabled = true;
    private String location = "data/seed";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
