/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Technical JPA entity storing BCrypt password hashes keyed by principal natural key (OPEN-05).
 */
package edu.adu.lms.security;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.regex.Pattern;

@Entity
@Table(name = "account_credentials")
public class AccountCredential {

    private static final Pattern BCRYPT_PATTERN = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$.{53}$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "principal_key", nullable = false, unique = true, length = 64)
    private String principalKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    protected AccountCredential() {
    }

    public AccountCredential(String principalKey, AccountType accountType, String passwordHash) {
        this.principalKey = principalKey;
        this.accountType = accountType;
        setPasswordHash(passwordHash);
    }

    public Long getId() {
        return id;
    }

    public String getPrincipalKey() {
        return principalKey;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || !BCRYPT_PATTERN.matcher(passwordHash).matches()) {
            throw new IllegalArgumentException("Password hash must be a valid BCrypt digest.");
        }
        this.passwordHash = passwordHash;
    }
}
