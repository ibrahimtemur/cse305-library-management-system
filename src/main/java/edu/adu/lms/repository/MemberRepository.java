/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for Member entity with case-insensitive lookup and specification filtering.
 */
package edu.adu.lms.repository;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long>, JpaSpecificationExecutor<Member> {

    Optional<Member> findByMemberId(String memberId);

    Optional<Member> findByMemberIdIgnoreCase(String memberId);

    Optional<Member> findByEmail(String email);

    Optional<Member> findByEmailIgnoreCase(String email);

    boolean existsByMemberIdIgnoreCase(String memberId);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    long countByStatus(MemberStatus status);

    List<Member> findByMemberType(MemberType memberType);

    List<Member> findByStatus(MemberStatus status);
}
