/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring Security UserDetails principal wrapping Librarian or Member metadata and suspension state.
 */
package edu.adu.lms.security;

import edu.adu.lms.domain.Librarian;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

public class LmsUserPrincipal implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String principalKey;
    private final String displayName;
    private final String email;
    private final String passwordHash;
    private final AccountType accountType;
    private final String role;
    private final MemberType memberType;
    private final MemberStatus memberStatus;

    private LmsUserPrincipal(
            String principalKey,
            String displayName,
            String email,
            String passwordHash,
            AccountType accountType,
            String role,
            MemberType memberType,
            MemberStatus memberStatus
    ) {
        this.principalKey = principalKey;
        this.displayName = displayName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.accountType = accountType;
        this.role = role;
        this.memberType = memberType;
        this.memberStatus = memberStatus;
    }

    public static LmsUserPrincipal forLibrarian(Librarian librarian, String passwordHash) {
        String resolvedRole = librarian.getRole() != null ? librarian.getRole() : Librarian.DEFAULT_ROLE;
        return new LmsUserPrincipal(
                librarian.getUsername(),
                librarian.getDisplayName(),
                librarian.getEmail(),
                passwordHash,
                AccountType.LIBRARIAN,
                resolvedRole,
                null,
                null
        );
    }

    public static LmsUserPrincipal forMember(Member member, String passwordHash) {
        return new LmsUserPrincipal(
                member.getMemberId(),
                member.getFirstName() + " " + member.getLastName(),
                member.getEmail(),
                passwordHash,
                AccountType.MEMBER,
                "ROLE_MEMBER",
                member.getMemberType(),
                member.getStatus()
        );
    }

    public String getPrincipalKey() {
        return principalKey;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmail() {
        return email;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public String getRole() {
        return role;
    }

    public MemberType getMemberType() {
        return memberType;
    }

    public MemberStatus getMemberStatus() {
        return memberStatus;
    }

    public boolean isLibrarian() {
        return accountType == AccountType.LIBRARIAN;
    }

    public boolean isMember() {
        return accountType == AccountType.MEMBER;
    }

    public boolean isSuspended() {
        return accountType == AccountType.MEMBER && memberStatus == MemberStatus.SUSPENDED;
    }

    public boolean canPerformCirculationActions() {
        return isLibrarian() || (isMember() && memberStatus == MemberStatus.ACTIVE);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return principalKey;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
