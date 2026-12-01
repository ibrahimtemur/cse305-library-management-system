/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Member entities.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByMemberId(String memberId);

    Optional<Member> findByMemberIdIgnoreCase(String memberId);

    Optional<Member> findByEmail(String email);

    Optional<Member> findByEmailIgnoreCase(String email);

    List<Member> findByMemberType(MemberType memberType);

    List<Member> findByStatus(MemberStatus status);
}
