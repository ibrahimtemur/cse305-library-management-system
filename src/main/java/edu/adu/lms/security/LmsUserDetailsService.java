/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Security UserDetailsService resolving Librarians and Members against BCrypt hashes.
 */
package edu.adu.lms.security;

import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Member;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.MemberRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class LmsUserDetailsService implements UserDetailsService {

    private final LibrarianRepository librarianRepository;
    private final MemberRepository memberRepository;
    private final AccountCredentialRepository accountCredentialRepository;

    public LmsUserDetailsService(
            LibrarianRepository librarianRepository,
            MemberRepository memberRepository,
            AccountCredentialRepository accountCredentialRepository
    ) {
        this.librarianRepository = librarianRepository;
        this.memberRepository = memberRepository;
        this.accountCredentialRepository = accountCredentialRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String rawIdentifier) throws UsernameNotFoundException {
        if (rawIdentifier == null || rawIdentifier.isBlank()) {
            throw new UsernameNotFoundException("Invalid credentials");
        }
        String identifier = rawIdentifier.trim();

        Optional<Librarian> librarian = librarianRepository.findByUsernameIgnoreCase(identifier)
                .or(() -> librarianRepository.findByEmailIgnoreCase(identifier));
        if (librarian.isPresent()) {
            Librarian staff = librarian.get();
            String passwordHash = requirePasswordHash(staff.getUsername());
            return LmsUserPrincipal.forLibrarian(staff, passwordHash);
        }

        Optional<Member> member = memberRepository.findByMemberIdIgnoreCase(identifier)
                .or(() -> memberRepository.findByEmailIgnoreCase(identifier));
        if (member.isPresent()) {
            Member borrower = member.get();
            String passwordHash = requirePasswordHash(borrower.getMemberId());
            return LmsUserPrincipal.forMember(borrower, passwordHash);
        }

        throw new UsernameNotFoundException("Invalid credentials");
    }

    private String requirePasswordHash(String principalKey) {
        return accountCredentialRepository.findByPrincipalKey(principalKey)
                .map(AccountCredential::getPasswordHash)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
    }
}
