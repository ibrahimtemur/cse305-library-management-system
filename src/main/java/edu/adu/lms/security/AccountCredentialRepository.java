/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Data JPA repository for technical BCrypt AccountCredential records.
 */
package edu.adu.lms.security;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountCredentialRepository extends JpaRepository<AccountCredential, Long> {

    Optional<AccountCredential> findByPrincipalKey(String principalKey);

    boolean existsByPrincipalKey(String principalKey);
}
