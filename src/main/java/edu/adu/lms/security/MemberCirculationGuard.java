/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: TDD Red stub for BR-011 suspended member circulation guard (LMS-003 AC-e).
 */
package edu.adu.lms.security;

import edu.adu.lms.domain.enums.MemberStatus;
import org.springframework.stereotype.Component;

@Component
public class MemberCirculationGuard {

    public boolean canBorrow(MemberStatus status) {
        throw new UnsupportedOperationException("Not implemented yet (TDD Red)");
    }

    public boolean canRenew(MemberStatus status) {
        throw new UnsupportedOperationException("Not implemented yet (TDD Red)");
    }

    public boolean canReserve(MemberStatus status) {
        throw new UnsupportedOperationException("Not implemented yet (TDD Red)");
    }
}
