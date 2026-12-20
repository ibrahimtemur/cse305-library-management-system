/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service stub for librarian member registration, update, and suspension (LMS-006 TDD Red).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.MemberRepository;
import edu.adu.lms.security.AccountCredentialRepository;
import edu.adu.lms.security.DemoAuthProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class MemberAdminService {

    public static final String SYNTHETIC_EMAIL_DOMAIN = "synthetic.lms.local";

    public MemberAdminService(
            MemberRepository memberRepository,
            AccountCredentialRepository accountCredentialRepository,
            PasswordEncoder passwordEncoder,
            DemoAuthProperties demoAuthProperties,
            Clock clock
    ) {
    }

    public Page<Member> search(String query, MemberType type, MemberStatus status, Pageable pageable) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public MemberStats getStats() {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public Member getMemberOrThrow(Long id) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public Member register(MemberForm form) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public Member update(Long id, MemberForm form) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public Member suspend(Long id) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public Member reactivate(Long id) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public static int quotaFor(MemberType memberType) {
        throw new UnsupportedOperationException("Not yet implemented");
    }

    public String initialDemoPasswordFor(MemberType memberType) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
