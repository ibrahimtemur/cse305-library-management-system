/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Integration tests for MemberAdminService registration, validation, update, and suspension (LMS-006).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.BookCopy;
import edu.adu.lms.domain.Loan;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.enums.LoanStatus;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.BookCopyRepository;
import edu.adu.lms.repository.BookRepository;
import edu.adu.lms.repository.LoanRepository;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.AccountCredential;
import edu.adu.lms.security.AccountCredentialRepository;
import edu.adu.lms.security.AccountType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class MemberAdminServiceTest {

    @Autowired
    private MemberAdminService memberAdminService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private AccountCredentialRepository accountCredentialRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private Clock clock;

    private MemberForm validForm(String memberId, String email, MemberType type) {
        MemberForm form = new MemberForm();
        form.setMemberId(memberId);
        form.setFirstName("Deniz");
        form.setLastName("Aydın");
        form.setEmail(email);
        form.setMemberType(type);
        form.setDepartment("Computer Engineering");
        return form;
    }

    @Test
    @DisplayName("AC-a: Registering STUDENT, ACADEMIC_STAFF, and ADMINISTRATIVE_STAFF creates ACTIVE members with 3/7/3 quotas and BCrypt credentials")
    void registerCreatesActiveMembersWithQuotasAndBcryptCredentials() {
        Member student = memberAdminService.register(
                validForm("syn-stu-0099", "SYN-STU-0099@synthetic.lms.local", MemberType.STUDENT));
        Member faculty = memberAdminService.register(
                validForm("SYN-STF-0099", "syn-stf-0099@synthetic.lms.local", MemberType.ACADEMIC_STAFF));
        Member adminStaff = memberAdminService.register(
                validForm("SYN-ADM-0099", "syn-adm-0099@synthetic.lms.local", MemberType.ADMINISTRATIVE_STAFF));

        LocalDate today = LocalDate.now(clock);
        assertThat(student.getMemberId()).isEqualTo("SYN-STU-0099");
        assertThat(student.getEmail()).isEqualTo("syn-stu-0099@synthetic.lms.local");
        assertThat(student.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(student.getRegisteredOn()).isEqualTo(today);
        assertThat(MemberAdminService.quotaFor(student.getMemberType())).isEqualTo(3);

        assertThat(faculty.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(MemberAdminService.quotaFor(faculty.getMemberType())).isEqualTo(7);

        assertThat(adminStaff.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(MemberAdminService.quotaFor(adminStaff.getMemberType())).isEqualTo(3);

        AccountCredential stuCred = accountCredentialRepository.findByPrincipalKey("SYN-STU-0099").orElseThrow();
        assertThat(stuCred.getAccountType()).isEqualTo(AccountType.MEMBER);
        assertThat(stuCred.getPasswordHash()).startsWith("$2a$");
        assertThat(passwordEncoder.matches("StudentPass2025!", stuCred.getPasswordHash())).isTrue();

        AccountCredential stfCred = accountCredentialRepository.findByPrincipalKey("SYN-STF-0099").orElseThrow();
        assertThat(passwordEncoder.matches("FacultyPass2025!", stfCred.getPasswordHash())).isTrue();

        AccountCredential admCred = accountCredentialRepository.findByPrincipalKey("SYN-ADM-0099").orElseThrow();
        assertThat(passwordEncoder.matches("AdminStaffPass2025!", admCred.getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("AC-b: Rejects duplicate memberId and duplicate email (case-insensitive) without orphan credentials")
    void registerRejectsDuplicateMemberIdAndEmail() {
        memberAdminService.register(validForm("SYN-STU-0101", "syn-stu-0101@synthetic.lms.local", MemberType.STUDENT));

        assertThatThrownBy(() -> memberAdminService.register(
                validForm("syn-stu-0101", "other-0101@synthetic.lms.local", MemberType.STUDENT)))
                .isInstanceOf(DuplicateMemberIdException.class);
        assertThat(accountCredentialRepository.existsByPrincipalKey("other-0101")).isFalse();

        assertThatThrownBy(() -> memberAdminService.register(
                validForm("SYN-STU-0102", "SYN-STU-0101@SYNTHETIC.LMS.LOCAL", MemberType.STUDENT)))
                .isInstanceOf(DuplicateEmailException.class);
        assertThat(accountCredentialRepository.existsByPrincipalKey("SYN-STU-0102")).isFalse();
    }

    @Test
    @DisplayName("AC-a & AC-b: Rejects invalid memberId pattern and prefix-to-memberType mismatch")
    void registerRejectsInvalidPatternAndTypeMismatch() {
        assertThatThrownBy(() -> memberAdminService.register(
                validForm("STU-0099", "bad1@synthetic.lms.local", MemberType.STUDENT)))
                .isInstanceOf(InvalidMemberIdException.class);

        assertThatThrownBy(() -> memberAdminService.register(
                validForm("SYN-STU-99", "bad2@synthetic.lms.local", MemberType.STUDENT)))
                .isInstanceOf(InvalidMemberIdException.class);

        assertThatThrownBy(() -> memberAdminService.register(
                validForm("SYN-STU-0103", "mismatch@synthetic.lms.local", MemberType.ACADEMIC_STAFF)))
                .isInstanceOf(InvalidMemberIdException.class);

        assertThatThrownBy(() -> memberAdminService.register(
                validForm("SYN-ADM-0104", "mismatch2@synthetic.lms.local", MemberType.STUDENT)))
                .isInstanceOf(InvalidMemberIdException.class);
    }

    @Test
    @DisplayName("AC-b (BR-018): Rejects non-synthetic email domains")
    void registerRejectsNonSyntheticEmailDomains() {
        assertThatThrownBy(() -> memberAdminService.register(
                validForm("SYN-STU-0105", "student@adu.edu.tr", MemberType.STUDENT)))
                .isInstanceOf(NonSyntheticEmailException.class);

        assertThatThrownBy(() -> memberAdminService.register(
                validForm("SYN-STU-0106", "student@gmail.com", MemberType.STUDENT)))
                .isInstanceOf(NonSyntheticEmailException.class);
    }

    @Test
    @DisplayName("ACT-S2-06: Enforces exact column length boundaries (100/101 name, 120/121 department, 150/151 email)")
    void registerEnforcesLengthBoundaries() {
        MemberForm boundaryOk = validForm("SYN-STU-0110", "a".repeat(130) + "@synthetic.lms.local", MemberType.STUDENT);
        boundaryOk.setFirstName("F".repeat(100));
        boundaryOk.setLastName("L".repeat(100));
        boundaryOk.setDepartment("D".repeat(120));
        assertThat(boundaryOk.getEmail()).hasSize(150);
        Member saved = memberAdminService.register(boundaryOk);
        assertThat(saved.getFirstName()).hasSize(100);
        assertThat(saved.getDepartment()).hasSize(120);

        MemberForm longFirst = validForm("SYN-STU-0111", "ok111@synthetic.lms.local", MemberType.STUDENT);
        longFirst.setFirstName("F".repeat(101));
        assertThatThrownBy(() -> memberAdminService.register(longFirst))
                .isInstanceOf(IllegalArgumentException.class);

        MemberForm longDept = validForm("SYN-STU-0112", "ok112@synthetic.lms.local", MemberType.STUDENT);
        longDept.setDepartment("D".repeat(121));
        assertThatThrownBy(() -> memberAdminService.register(longDept))
                .isInstanceOf(IllegalArgumentException.class);

        MemberForm longEmail = validForm("SYN-STU-0113", "a".repeat(131) + "@synthetic.lms.local", MemberType.STUDENT);
        assertThat(longEmail.getEmail()).hasSize(151);
        assertThatThrownBy(() -> memberAdminService.register(longEmail))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("AC-c: Updating profile persists changes while keeping memberId, status, and registeredOn immutable")
    void updatePreservesImmutableFieldsAndChecksEmailUniqueness() {
        Member first = memberAdminService.register(
                validForm("SYN-STU-0120", "first120@synthetic.lms.local", MemberType.STUDENT));
        memberAdminService.register(
                validForm("SYN-STU-0121", "second121@synthetic.lms.local", MemberType.STUDENT));
        LocalDate originalRegisteredOn = first.getRegisteredOn();

        MemberForm edit = validForm("SYN-STF-9999", "first120@synthetic.lms.local", MemberType.STUDENT);
        edit.setFirstName("Updated");
        edit.setLastName("Patron");
        edit.setDepartment("Software Engineering");

        Member updated = memberAdminService.update(first.getId(), edit);
        assertThat(updated.getMemberId()).isEqualTo("SYN-STU-0120");
        assertThat(updated.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(updated.getRegisteredOn()).isEqualTo(originalRegisteredOn);
        assertThat(updated.getFirstName()).isEqualTo("Updated");
        assertThat(updated.getDepartment()).isEqualTo("Software Engineering");

        MemberForm dupEmail = validForm("SYN-STU-0120", "SECOND121@synthetic.lms.local", MemberType.STUDENT);
        assertThatThrownBy(() -> memberAdminService.update(first.getId(), dupEmail))
                .isInstanceOf(DuplicateEmailException.class);

        MemberForm badDomain = validForm("SYN-STU-0120", "updated@example.com", MemberType.STUDENT);
        assertThatThrownBy(() -> memberAdminService.update(first.getId(), badDomain))
                .isInstanceOf(NonSyntheticEmailException.class);
    }

    @Test
    @DisplayName("AC-d: Suspend and reactivate enforce status guards and leave existing loans untouched")
    void suspendAndReactivateEnforceGuardsAndPreserveLoans() {
        Member member = memberAdminService.register(
                validForm("SYN-STU-0130", "syn-stu-0130@synthetic.lms.local", MemberType.STUDENT));

        Book book = bookRepository.saveAndFlush(new Book(
                "9780132350884", "Clean Code", null, List.of("Robert Martin"),
                "Prentice Hall", 2008, "Computer Science", List.of("Software"),
                464, null, null, null, false));
        BookCopy copy = bookCopyRepository.saveAndFlush(new BookCopy("LMS-COPY-9001", book, BookCopyStatus.LOANED));
        Loan activeLoan = loanRepository.saveAndFlush(new Loan(
                "LOAN-TEST-9001", member, copy, LocalDate.now(clock).minusDays(2),
                LocalDate.now(clock).plusDays(28), null, LoanStatus.ACTIVE, 0, null, null, null));

        assertThatThrownBy(() -> memberAdminService.reactivate(member.getId()))
                .isInstanceOf(IllegalMemberStatusException.class);

        Member suspended = memberAdminService.suspend(member.getId());
        assertThat(suspended.getStatus()).isEqualTo(MemberStatus.SUSPENDED);
        assertThat(loanRepository.findById(activeLoan.getId()).orElseThrow().getStatus()).isEqualTo(LoanStatus.ACTIVE);

        assertThatThrownBy(() -> memberAdminService.suspend(member.getId()))
                .isInstanceOf(IllegalMemberStatusException.class);

        Member reactivated = memberAdminService.reactivate(member.getId());
        assertThat(reactivated.getStatus()).isEqualTo(MemberStatus.ACTIVE);
        assertThat(memberRepository.findById(member.getId()).orElseThrow().getStatus()).isEqualTo(MemberStatus.ACTIVE);
    }

    @Test
    @DisplayName("REV-S2-001: Updating a member profile rejects changing immutable memberType")
    void revS2001UpdateRejectsChangingMemberType() {
        Member student = memberAdminService.register(
                validForm("SYN-STU-0140", "syn-stu-0140@synthetic.lms.local", MemberType.STUDENT));

        MemberForm tampered = validForm("SYN-STU-0140", "syn-stu-0140@synthetic.lms.local", MemberType.ACADEMIC_STAFF);
        tampered.setFirstName("Attempted");

        assertThatThrownBy(() -> memberAdminService.update(student.getId(), tampered))
                .isInstanceOf(InvalidMemberTypeChangeException.class)
                .hasMessageContaining("STUDENT")
                .hasMessageContaining("ACADEMIC_STAFF");

        Member persisted = memberRepository.findById(student.getId()).orElseThrow();
        assertThat(persisted.getMemberType()).isEqualTo(MemberType.STUDENT);
        assertThat(persisted.getFirstName()).isEqualTo("Deniz");
    }
}
