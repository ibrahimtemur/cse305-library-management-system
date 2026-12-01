/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Library staff JPA entity matching the HW01 Librarian conceptual class (no credentials stored).
 */
package edu.adu.lms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "librarians")
public class Librarian {

    public static final String DEFAULT_ROLE = "ROLE_LIBRARIAN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 64)
    private String username;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "role", nullable = false, length = 32)
    private String role = DEFAULT_ROLE;

    protected Librarian() {
    }

    public Librarian(String username, String displayName, String email) {
        this(username, displayName, email, DEFAULT_ROLE);
    }

    public Librarian(String username, String displayName, String email, String role) {
        this.username = username;
        this.displayName = displayName;
        this.email = email;
        this.role = role == null ? DEFAULT_ROLE : role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role == null ? DEFAULT_ROLE : role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Librarian other)) {
            return false;
        }
        return username != null && Objects.equals(username, other.username);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
