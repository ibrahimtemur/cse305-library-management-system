/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Transactional, idempotent seeder generating BCrypt hashes for seeded accounts (OPEN-05).
 */
package edu.adu.lms.security;

import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Member;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Populates missing {@link AccountCredential} rows with BCrypt hashes for seeded librarians and members.
 */
@Service
public class DemoCredentialSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoCredentialSeeder.class);

    private final LibrarianRepository librarianRepository;
    private final MemberRepository memberRepository;
    private final AccountCredentialRepository accountCredentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final DemoAuthProperties demoAuthProperties;

    public DemoCredentialSeeder(
            LibrarianRepository librarianRepository,
            MemberRepository memberRepository,
            AccountCredentialRepository accountCredentialRepository,
            PasswordEncoder passwordEncoder,
            DemoAuthProperties demoAuthProperties
    ) {
        this.librarianRepository = librarianRepository;
        this.memberRepository = memberRepository;
        this.accountCredentialRepository = accountCredentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoAuthProperties = demoAuthProperties;
    }

    /**
     * Generates BCrypt credentials for any seeded librarian or member that does not yet have one.
     *
     * @return number of newly created credential records
     */
    @Transactional
    public int seedMissingCredentials() {
        List<AccountCredential> newCredentials = new ArrayList<>();

        for (Librarian librarian : librarianRepository.findAll()) {
            String key = librarian.getUsername();
            if (!accountCredentialRepository.existsByPrincipalKey(key)) {
                String hash = passwordEncoder.encode(demoAuthProperties.getLibrarianPassword());
                newCredentials.add(new AccountCredential(key, AccountType.LIBRARIAN, hash));
            }
        }

        for (Member member : memberRepository.findAll()) {
            String key = member.getMemberId();
            if (!accountCredentialRepository.existsByPrincipalKey(key)) {
                String hash = passwordEncoder.encode(demoAuthProperties.passwordFor(member.getMemberType()));
                newCredentials.add(new AccountCredential(key, AccountType.MEMBER, hash));
            }
        }

        if (!newCredentials.isEmpty()) {
            accountCredentialRepository.saveAll(newCredentials);
            log.info("Initialized {} BCrypt synthetic demo credential records.", newCredentials.size());
        } else {
            log.debug("Demo credential seeder skipped: all seeded accounts already have BCrypt credentials.");
        }
        return newCredentials.size();
    }
}
