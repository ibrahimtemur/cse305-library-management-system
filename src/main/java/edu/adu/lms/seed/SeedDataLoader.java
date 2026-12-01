/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional Seed v2 JSON loader service (TDD Red stub).
 */
package edu.adu.lms.seed;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;

/**
 * Idempotent service that loads Seed v2 JSON files into H2 in foreign-key order with date shifting.
 */
@Service
public class SeedDataLoader {

    @Transactional
    public boolean loadIfEmpty() {
        throw new UnsupportedOperationException("Not yet implemented (TDD Red)");
    }

    @Transactional
    public boolean loadFrom(Path seedDirectory) {
        throw new UnsupportedOperationException("Not yet implemented (TDD Red)");
    }
}
