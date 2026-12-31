/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for MemberCirculationGuard status predicates and AuthorizationManager fail-closed logic (ACT-S2-01).
 */
package edu.adu.lms.unit;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.LmsUserPrincipal;
import edu.adu.lms.security.MemberCirculationGuard;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberCirculationGuardUnitTest {

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private MemberCirculationGuard guard;

    private final RequestAuthorizationContext ctx = new RequestAuthorizationContext(new MockHttpServletRequest());

    @Test
    @DisplayName("canBorrow/canRenew/canReserve return true only for ACTIVE status")
    void statusPredicates() {
        assertThat(guard.canBorrow(MemberStatus.ACTIVE)).isTrue();
        assertThat(guard.canRenew(MemberStatus.ACTIVE)).isTrue();
        assertThat(guard.canReserve(MemberStatus.ACTIVE)).isTrue();
        assertThat(guard.canBorrow(MemberStatus.SUSPENDED)).isFalse();
        assertThat(guard.canRenew(MemberStatus.SUSPENDED)).isFalse();
        assertThat(guard.canReserve(MemberStatus.SUSPENDED)).isFalse();
        assertThat(guard.canBorrow(null)).isFalse();
    }

    @Test
    @DisplayName("AuthorizationManager denies null, anonymous, non-member, and non-LmsUserPrincipal")
    void managerDeniesInvalidPrincipals() {
        var mgr = guard.activeMemberAuthorizationManager();
        assertThat(mgr.check(() -> null, ctx).isGranted()).isFalse();

        var anon = new AnonymousAuthenticationToken("k", "p", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
        assertThat(mgr.check(() -> anon, ctx).isGranted()).isFalse();

        var librarian = new UsernamePasswordAuthenticationToken("lib", "pw", List.of(new SimpleGrantedAuthority("ROLE_LIBRARIAN")));
        assertThat(mgr.check(() -> librarian, ctx).isGranted()).isFalse();

        var stringMember = new UsernamePasswordAuthenticationToken("str", "pw", List.of(new SimpleGrantedAuthority("ROLE_MEMBER")));
        assertThat(mgr.check(() -> stringMember, ctx).isGranted()).isFalse();
    }

    @Test
    @DisplayName("AuthorizationManager performs live DB lookup and fails closed for SUSPENDED or missing member")
    void managerChecksLiveDbStatus() {
        var mgr = guard.activeMemberAuthorizationManager();
        Member active = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", LocalDate.now());
        Member suspended = new Member("SYN-STU-0001", "A", "B", "a@synthetic.lms.local", MemberType.STUDENT, MemberStatus.SUSPENDED, "CSE", LocalDate.now());
        LmsUserPrincipal principal = LmsUserPrincipal.forMember(active, "pw");
        var auth = new UsernamePasswordAuthenticationToken(principal, "pw", principal.getAuthorities());

        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(active));
        AuthorizationDecision ok = mgr.check(() -> auth, ctx);
        assertThat(ok.isGranted()).isTrue();

        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.of(suspended));
        assertThat(mgr.check(() -> auth, ctx).isGranted()).isFalse();

        when(memberRepository.findByMemberIdIgnoreCase("SYN-STU-0001")).thenReturn(Optional.empty());
        assertThat(mgr.check(() -> auth, ctx).isGranted()).isFalse();
    }
}
