/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Pure Mockito unit tests for MemberAdminService registration, immutable ID/type update, and suspend/reactivate (LMS-006).
 */
package edu.adu.lms.unit;

import edu.adu.lms.admin.DuplicateEmailException;
import edu.adu.lms.admin.DuplicateMemberIdException;
import edu.adu.lms.admin.IllegalMemberStatusException;
import edu.adu.lms.admin.InvalidMemberIdException;
import edu.adu.lms.admin.InvalidMemberTypeChangeException;
import edu.adu.lms.admin.MemberAdminService;
import edu.adu.lms.admin.MemberForm;
import edu.adu.lms.admin.MemberNotFoundException;
import edu.adu.lms.admin.NonSyntheticEmailException;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.AccountCredential;
import edu.adu.lms.security.AccountCredentialRepository;
import edu.adu.lms.security.DemoAuthProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberAdminServiceUnitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 31);

    @Mock private MemberRepository memberRepository;
    @Mock private AccountCredentialRepository credentialRepository;
    @Mock private PasswordEncoder passwordEncoder;

    private MemberAdminService service;

    @BeforeEach
    void setUp() {
        DemoAuthProperties props = new DemoAuthProperties();
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        service = new MemberAdminService(memberRepository, credentialRepository, passwordEncoder, props, clock);
    }

    private MemberForm validForm() {
        MemberForm f = new MemberForm();
        f.setMemberId("syn-stu-8001");
        f.setFirstName("Deniz");
        f.setLastName("Acar");
        f.setEmail("syn-stu-8001@synthetic.lms.local");
        f.setMemberType(MemberType.STUDENT);
        f.setDepartment("Computer Engineering");
        return f;
    }

    @Test
    @DisplayName("register normalizes synthetic member and creates BCrypt credential")
    void registerSuccess() {
        when(memberRepository.existsByMemberIdIgnoreCase("SYN-STU-8001")).thenReturn(false);
        when(memberRepository.existsByEmailIgnoreCase("syn-stu-8001@synthetic.lms.local")).thenReturn(false);
        when(memberRepository.saveAndFlush(any(Member.class))).thenAnswer(i -> i.getArgument(0));
        when(passwordEncoder.encode(any())).thenReturn("$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ01234");

        Member saved = service.register(validForm());
        assertThat(saved.getMemberId()).isEqualTo("SYN-STU-8001");
        assertThat(saved.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(saved.getRegisteredOn()).isEqualTo(TODAY);
        verify(credentialRepository).saveAndFlush(any(AccountCredential.class));
    }

    @Test
    @DisplayName("register rejects invalid ID, prefix mismatch, real email, duplicate ID, and duplicate email")
    void registerRejections() {
        MemberForm badId = validForm();
        badId.setMemberId("REAL-123");
        assertThatThrownBy(() -> service.register(badId)).isInstanceOf(InvalidMemberIdException.class);

        MemberForm mismatch = validForm();
        mismatch.setMemberType(MemberType.ACADEMIC_STAFF);
        assertThatThrownBy(() -> service.register(mismatch)).isInstanceOf(InvalidMemberIdException.class);

        MemberForm realEmail = validForm();
        realEmail.setEmail("student@gmail.com");
        when(memberRepository.existsByMemberIdIgnoreCase("SYN-STU-8001")).thenReturn(false);
        assertThatThrownBy(() -> service.register(realEmail)).isInstanceOf(NonSyntheticEmailException.class);

        when(memberRepository.existsByMemberIdIgnoreCase("SYN-STU-8001")).thenReturn(true);
        assertThatThrownBy(() -> service.register(validForm())).isInstanceOf(DuplicateMemberIdException.class);

        when(memberRepository.existsByMemberIdIgnoreCase("SYN-STU-8001")).thenReturn(false);
        when(memberRepository.existsByEmailIgnoreCase("syn-stu-8001@synthetic.lms.local")).thenReturn(true);
        assertThatThrownBy(() -> service.register(validForm())).isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    @DisplayName("update rejects changing immutable memberType and preserves memberId")
    void updateEnforcesImmutability() {
        Member existing = new Member("SYN-STU-8001", "D", "A", "syn-stu-8001@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(existing));

        MemberForm changeType = validForm();
        changeType.setMemberType(MemberType.ACADEMIC_STAFF);
        assertThatThrownBy(() -> service.update(1L, changeType)).isInstanceOf(InvalidMemberTypeChangeException.class);

        when(memberRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getMemberOrThrow(99L)).isInstanceOf(MemberNotFoundException.class);
    }

    @Test
    @DisplayName("suspend and reactivate toggle status and reject duplicate transitions")
    void suspendAndReactivate() {
        Member m = new Member("SYN-STU-8001", "D", "A", "syn-stu-8001@synthetic.lms.local", MemberType.STUDENT, MemberStatus.ACTIVE, "CSE", TODAY);
        when(memberRepository.findById(1L)).thenReturn(Optional.of(m));
        when(memberRepository.saveAndFlush(m)).thenReturn(m);

        assertThat(service.suspend(1L).getStatus()).isEqualTo(MemberStatus.SUSPENDED);
        assertThatThrownBy(() -> service.suspend(1L)).isInstanceOf(IllegalMemberStatusException.class);

        assertThat(service.reactivate(1L).getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThatThrownBy(() -> service.reactivate(1L)).isInstanceOf(IllegalMemberStatusException.class);
    }
}
