/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: JPA Specification tests for member directory search, filtering, and LIKE escaping (LMS-006).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import edu.adu.lms.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class MemberSpecificationsTest {

    @Autowired
    private MemberRepository memberRepository;

    @BeforeEach
    void setUp() {
        memberRepository.saveAndFlush(new Member(
                "SYN-STU-0201", "Selin", "Kaya", "selin.kaya@synthetic.lms.local",
                MemberType.STUDENT, MemberStatus.ACTIVE, "Computer Engineering", LocalDate.of(2026, 1, 10)));
        memberRepository.saveAndFlush(new Member(
                "SYN-STF-0202", "Arda", "Yılmaz", "arda.yilmaz@synthetic.lms.local",
                MemberType.ACADEMIC_STAFF, MemberStatus.SUSPENDED, "Physics", LocalDate.of(2026, 2, 12)));
        memberRepository.saveAndFlush(new Member(
                "SYN-ADM-0203", "Ece_100%", "Demir", "ece.demir@synthetic.lms.local",
                MemberType.ADMINISTRATIVE_STAFF, MemberStatus.ACTIVE, "Library Directorate", LocalDate.of(2026, 3, 15)));
    }

    @Test
    @DisplayName("Searches case-insensitively across memberId, firstName, lastName, email, and full name")
    void searchesAcrossFieldsCaseInsensitively() {
        assertThat(memberRepository.findAll(MemberSpecifications.fromFilters("syn-stf-0202", null, null)))
                .extracting(Member::getMemberId).containsExactly("SYN-STF-0202");

        assertThat(memberRepository.findAll(MemberSpecifications.fromFilters("selin kaya", null, null)))
                .extracting(Member::getMemberId).containsExactly("SYN-STU-0201");

        assertThat(memberRepository.findAll(MemberSpecifications.fromFilters("demir@synthetic", null, null)))
                .extracting(Member::getMemberId).containsExactly("SYN-ADM-0203");
    }

    @Test
    @DisplayName("Filters by memberType, status, and combined criteria")
    void filtersByTypeAndStatus() {
        assertThat(memberRepository.findAll(MemberSpecifications.fromFilters(null, MemberType.ACADEMIC_STAFF, null)))
                .extracting(Member::getMemberId).containsExactly("SYN-STF-0202");

        assertThat(memberRepository.findAll(MemberSpecifications.fromFilters(null, null, MemberStatus.SUSPENDED)))
                .extracting(Member::getMemberId).containsExactly("SYN-STF-0202");

        List<Member> combined = memberRepository.findAll(
                MemberSpecifications.fromFilters("SYN-", MemberType.STUDENT, MemberStatus.ACTIVE));
        assertThat(combined).extracting(Member::getMemberId).containsExactly("SYN-STU-0201");
    }

    @Test
    @DisplayName("Escapes SQL LIKE wildcards % and _ literally")
    void escapesLikeWildcards() {
        assertThat(memberRepository.findAll(MemberSpecifications.matchesText("100%")))
                .extracting(Member::getMemberId).containsExactly("SYN-ADM-0203");

        assertThat(memberRepository.findAll(MemberSpecifications.matchesText("Ece_100")))
                .extracting(Member::getMemberId).containsExactly("SYN-ADM-0203");

        assertThat(memberRepository.findAll(MemberSpecifications.matchesText("%")))
                .extracting(Member::getMemberId).containsExactly("SYN-ADM-0203");
    }
}
