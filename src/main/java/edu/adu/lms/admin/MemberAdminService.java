/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service for librarian member registration, profile updates, and suspension/reactivation (LMS-006).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.AccountCredential;
import edu.adu.lms.security.AccountCredentialRepository;
import edu.adu.lms.security.AccountType;
import edu.adu.lms.security.DemoAuthProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class MemberAdminService {

    public static final String SYNTHETIC_EMAIL_DOMAIN = "synthetic.lms.local";
    private static final Pattern MEMBER_ID_PATTERN = Pattern.compile("^SYN-(STU|STF|ADM)-\\d{4}$");
    private static final Pattern SYNTHETIC_EMAIL_PATTERN = Pattern.compile("^[a-z0-9._%+-]+@synthetic\\.lms\\.local$");

    private final MemberRepository memberRepository;
    private final AccountCredentialRepository accountCredentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final DemoAuthProperties demoAuthProperties;
    private final Clock clock;

    public MemberAdminService(
            MemberRepository memberRepository,
            AccountCredentialRepository accountCredentialRepository,
            PasswordEncoder passwordEncoder,
            DemoAuthProperties demoAuthProperties,
            Clock clock
    ) {
        this.memberRepository = memberRepository;
        this.accountCredentialRepository = accountCredentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoAuthProperties = demoAuthProperties;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Page<Member> search(String query, MemberType type, MemberStatus status, Pageable pageable) {
        return memberRepository.findAll(MemberSpecifications.fromFilters(query, type, status), pageable);
    }

    @Transactional(readOnly = true)
    public MemberStats getStats() {
        long total = memberRepository.count();
        long active = memberRepository.countByStatus(MemberStatus.ACTIVE);
        long suspended = memberRepository.countByStatus(MemberStatus.SUSPENDED);
        return new MemberStats(total, active, suspended);
    }

    @Transactional(readOnly = true)
    public Member getMemberOrThrow(Long id) {
        if (id == null) {
            throw new MemberNotFoundException("null");
        }
        return memberRepository.findById(id)
                .orElseThrow(() -> new MemberNotFoundException(id));
    }

    /**
     * Registers a new synthetic member as ACTIVE and provisions a matching BCrypt demo credential atomically.
     */
    @Transactional
    public Member register(MemberForm form) {
        if (form == null) {
            throw new IllegalArgumentException("Member form must not be null.");
        }
        MemberType type = requireMemberType(form.getMemberType());
        String memberId = validateAndNormalizeMemberId(form.getMemberId(), type);
        if (memberRepository.existsByMemberIdIgnoreCase(memberId)) {
            throw new DuplicateMemberIdException(memberId);
        }

        String firstName = requireBoundedText(form.getFirstName(), MemberForm.MAX_NAME_LENGTH, "First name");
        String lastName = requireBoundedText(form.getLastName(), MemberForm.MAX_NAME_LENGTH, "Last name");
        String department = requireBoundedText(form.getDepartment(), MemberForm.MAX_DEPARTMENT_LENGTH, "Department");
        String email = validateAndNormalizeSyntheticEmail(form.getEmail());

        if (memberRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }

        Member member = new Member(
                memberId,
                firstName,
                lastName,
                email,
                type,
                MemberStatus.ACTIVE,
                department,
                LocalDate.now(clock)
        );
        Member saved = memberRepository.saveAndFlush(member);

        String hash = passwordEncoder.encode(demoAuthProperties.passwordFor(type));
        accountCredentialRepository.saveAndFlush(new AccountCredential(memberId, AccountType.MEMBER, hash));
        return saved;
    }

    /**
     * Updates mutable member profile fields while keeping memberId, memberType, status, and registeredOn immutable (FR-007).
     */
    @Transactional
    public Member update(Long id, MemberForm form) {
        if (form == null) {
            throw new IllegalArgumentException("Member form must not be null.");
        }
        Member member = getMemberOrThrow(id);
        MemberType type = requireMemberType(form.getMemberType());
        if (type != member.getMemberType()) {
            throw new InvalidMemberTypeChangeException(member.getMemberId(), member.getMemberType(), type);
        }
        String firstName = requireBoundedText(form.getFirstName(), MemberForm.MAX_NAME_LENGTH, "First name");
        String lastName = requireBoundedText(form.getLastName(), MemberForm.MAX_NAME_LENGTH, "Last name");
        String department = requireBoundedText(form.getDepartment(), MemberForm.MAX_DEPARTMENT_LENGTH, "Department");
        String email = validateAndNormalizeSyntheticEmail(form.getEmail());

        if (memberRepository.existsByEmailIgnoreCaseAndIdNot(email, member.getId())) {
            throw new DuplicateEmailException(email);
        }

        member.setFirstName(firstName);
        member.setLastName(lastName);
        member.setEmail(email);
        member.setDepartment(department);
        return memberRepository.saveAndFlush(member);
    }

    /**
     * Suspends an ACTIVE member without altering existing loans or reservations (BR-011).
     */
    @Transactional
    public Member suspend(Long id) {
        Member member = getMemberOrThrow(id);
        if (member.getStatus() == MemberStatus.SUSPENDED) {
            throw new IllegalMemberStatusException("Member " + member.getMemberId() + " is already SUSPENDED.");
        }
        member.setStatus(MemberStatus.SUSPENDED);
        return memberRepository.saveAndFlush(member);
    }

    /**
     * Restores a SUSPENDED member to ACTIVE status.
     * Note: unpaid-fine settlement blocking belongs to Sprint 3 (LMS-011), not LMS-006.
     */
    @Transactional
    public Member reactivate(Long id) {
        Member member = getMemberOrThrow(id);
        if (member.getStatus() == MemberStatus.ACTIVE) {
            throw new IllegalMemberStatusException("Member " + member.getMemberId() + " is already ACTIVE.");
        }
        member.setStatus(MemberStatus.ACTIVE);
        return memberRepository.saveAndFlush(member);
    }

    public static int quotaFor(MemberType memberType) {
        if (memberType == null) {
            throw new IllegalArgumentException("Member type is required.");
        }
        return switch (memberType) {
            case ACADEMIC_STAFF -> 7;
            case STUDENT, ADMINISTRATIVE_STAFF -> 3;
        };
    }

    public String initialDemoPasswordFor(MemberType memberType) {
        return demoAuthProperties.passwordFor(requireMemberType(memberType));
    }

    private static MemberType requireMemberType(MemberType type) {
        if (type == null) {
            throw new IllegalArgumentException("Member type is required.");
        }
        return type;
    }

    private static String validateAndNormalizeMemberId(String rawMemberId, MemberType type) {
        if (rawMemberId == null || rawMemberId.isBlank()) {
            throw new InvalidMemberIdException("Member ID is required (e.g., SYN-STU-0099).");
        }
        String normalized = rawMemberId.trim().toUpperCase(Locale.ROOT);
        if (normalized.length() > MemberForm.MAX_MEMBER_ID_LENGTH) {
            throw new InvalidMemberIdException("Member ID must not exceed 32 characters.");
        }
        Matcher matcher = MEMBER_ID_PATTERN.matcher(normalized);
        if (!matcher.matches()) {
            throw new InvalidMemberIdException(
                    "Member ID must match SYN-STU-####, SYN-STF-####, or SYN-ADM-####.");
        }
        String prefix = matcher.group(1);
        String expectedPrefix = expectedPrefixFor(type);
        if (!expectedPrefix.equals(prefix)) {
            throw new InvalidMemberIdException(
                    "Member ID prefix 'SYN-" + prefix + "-' does not match member type " + type
                            + " (expected 'SYN-" + expectedPrefix + "-').");
        }
        return normalized;
    }

    private static String expectedPrefixFor(MemberType type) {
        return switch (type) {
            case STUDENT -> "STU";
            case ACADEMIC_STAFF -> "STF";
            case ADMINISTRATIVE_STAFF -> "ADM";
        };
    }

    private static String validateAndNormalizeSyntheticEmail(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new IllegalArgumentException("Synthetic email is required.");
        }
        String normalized = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > MemberForm.MAX_EMAIL_LENGTH) {
            throw new IllegalArgumentException("Email must not exceed 150 characters.");
        }
        if (!SYNTHETIC_EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new NonSyntheticEmailException(
                    "Email must be a valid synthetic address ending with @" + SYNTHETIC_EMAIL_DOMAIN + " (BR-018).");
        }
        return normalized;
    }

    private static String requireBoundedText(String raw, int maxLength, String fieldLabel) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(fieldLabel + " is required.");
        }
        String trimmed = raw.trim();
        if (trimmed.length() > maxLength) {
            throw new IllegalArgumentException(fieldLabel + " must not exceed " + maxLength + " characters.");
        }
        return trimmed;
    }
}
