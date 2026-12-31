/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for LmsUserDetailsService lookup, email fallback, and missing credential handling.
 */
package edu.adu.lms.unit;

import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.LibrarianRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.AccountCredential;
import edu.adu.lms.security.AccountCredentialRepository;
import edu.adu.lms.security.AccountType;
import edu.adu.lms.security.LmsUserDetailsService;
import edu.adu.lms.security.LmsUserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LmsUserDetailsServiceUnitTest {

    private static final String SYNTHETIC_BCRYPT_HASH = "$2a$10$" + "a".repeat(53);

    @Mock
    private LibrarianRepository librarianRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private AccountCredentialRepository accountCredentialRepository;

    @InjectMocks
    private LmsUserDetailsService service;

    private final Librarian librarian = new Librarian("SYN-LIB-0001", "Synthetic Staff",
            "syn-lib-0001@synthetic.lms.local");
    private final Member member = new Member("SYN-STU-0001", "Synthetic", "Borrower",
            "syn-stu-0001@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE,
            "CSE", LocalDate.of(2026, 10, 1));

    @Test
    @DisplayName("A trimmed case-insensitive username resolves the librarian before any member lookup")
    void findsLibrarianByUsername() {
        when(librarianRepository.findByUsernameIgnoreCase("syn-Lib-0001")).thenReturn(Optional.of(librarian));
        stubCredential(librarian.getUsername(), AccountType.LIBRARIAN);

        var principal = (LmsUserPrincipal) service.loadUserByUsername("  syn-Lib-0001  ");

        assertThat(principal.getPrincipalKey()).isEqualTo(librarian.getUsername());
        assertThat(principal.getEmail()).isEqualTo(librarian.getEmail());
        assertThat(principal.getPassword()).isEqualTo(SYNTHETIC_BCRYPT_HASH);
        assertThat(principal.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_LIBRARIAN");
        assertThat(principal.isLibrarian()).isTrue();
        verify(librarianRepository, never()).findByEmailIgnoreCase("syn-Lib-0001");
        verifyNoInteractions(memberRepository);
    }

    @Test
    @DisplayName("Librarian email fallback uses the stored username for credentials")
    void findsLibrarianByEmail() {
        String email = librarian.getEmail();
        when(librarianRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(librarian));
        stubCredential(librarian.getUsername(), AccountType.LIBRARIAN);

        var principal = (LmsUserPrincipal) service.loadUserByUsername(email);

        assertThat(principal.getPrincipalKey()).isEqualTo(librarian.getUsername());
        InOrder order = inOrder(librarianRepository, accountCredentialRepository);
        order.verify(librarianRepository).findByUsernameIgnoreCase(email);
        order.verify(librarianRepository).findByEmailIgnoreCase(email);
        order.verify(accountCredentialRepository).findByPrincipalKey(librarian.getUsername());
        verifyNoInteractions(memberRepository);
    }

    @Test
    @DisplayName("A trimmed case-insensitive member ID resolves borrower metadata and authority")
    void findsMemberById() {
        when(memberRepository.findByMemberIdIgnoreCase("syn-Stu-0001")).thenReturn(Optional.of(member));
        stubCredential(member.getMemberId(), AccountType.MEMBER);

        var principal = (LmsUserPrincipal) service.loadUserByUsername("  syn-Stu-0001  ");

        assertThat(principal.getPrincipalKey()).isEqualTo(member.getMemberId());
        assertThat(principal.getDisplayName()).isEqualTo("Synthetic Borrower");
        assertThat(principal.getEmail()).isEqualTo(member.getEmail());
        assertThat(principal.getPassword()).isEqualTo(SYNTHETIC_BCRYPT_HASH);
        assertThat(principal.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_MEMBER");
        assertThat(principal.getMemberType()).isEqualTo(MemberType.STUDENT);
        assertThat(principal.getMemberStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(principal.isLibrarian()).isFalse();
        verify(memberRepository, never()).findByEmailIgnoreCase("syn-Stu-0001");
    }

    @Test
    @DisplayName("Member email is checked last and credentials use the stored member ID")
    void findsMemberByEmail() {
        String email = member.getEmail();
        when(memberRepository.findByEmailIgnoreCase(email)).thenReturn(Optional.of(member));
        stubCredential(member.getMemberId(), AccountType.MEMBER);

        var principal = (LmsUserPrincipal) service.loadUserByUsername(email);

        assertThat(principal.getPrincipalKey()).isEqualTo(member.getMemberId());
        InOrder order = inOrder(librarianRepository, memberRepository, accountCredentialRepository);
        verifyLookupSequence(order, email);
        order.verify(accountCredentialRepository).findByPrincipalKey(member.getMemberId());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    @DisplayName("Null or blank identifiers fail before any repository lookup")
    void rejectsBlankIdentifier(String identifier) {
        assertRejected(identifier);
        verifyNoInteractions(librarianRepository, memberRepository, accountCredentialRepository);
    }

    @Test
    @DisplayName("Unknown identifiers exhaust both lookup paths without requesting credentials")
    void rejectsUnknownIdentifier() {
        String identifier = "SYN-UNKNOWN-0001";
        assertRejected(identifier);
        verifyLookupSequence(inOrder(librarianRepository, memberRepository), identifier);
        verifyNoInteractions(accountCredentialRepository);
    }

    @Test
    @DisplayName("A librarian without credentials cannot fall through to member lookup")
    void rejectsMissingLibrarianCredential() {
        String username = librarian.getUsername();
        when(librarianRepository.findByUsernameIgnoreCase(username)).thenReturn(Optional.of(librarian));

        assertRejected(username);
        verify(accountCredentialRepository).findByPrincipalKey(username);
        verifyNoInteractions(memberRepository);
    }

    @Test
    @DisplayName("A member without credentials cannot authenticate")
    void rejectsMissingMemberCredential() {
        String id = member.getMemberId();
        when(memberRepository.findByMemberIdIgnoreCase(id)).thenReturn(Optional.of(member));

        assertRejected(id);
        verify(accountCredentialRepository).findByPrincipalKey(id);
    }

    private void stubCredential(String key, AccountType type) {
        when(accountCredentialRepository.findByPrincipalKey(key))
                .thenReturn(Optional.of(new AccountCredential(key, type, SYNTHETIC_BCRYPT_HASH)));
    }

    private void verifyLookupSequence(InOrder order, String identifier) {
        order.verify(librarianRepository).findByUsernameIgnoreCase(identifier);
        order.verify(librarianRepository).findByEmailIgnoreCase(identifier);
        order.verify(memberRepository).findByMemberIdIgnoreCase(identifier);
        order.verify(memberRepository).findByEmailIgnoreCase(identifier);
    }

    private void assertRejected(String identifier) {
        assertThatThrownBy(() -> service.loadUserByUsername(identifier))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Invalid credentials");
    }
}
