/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Thrown when a profile update attempts to change a member's immutable memberType (REV-S2-001, FR-007).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.enums.MemberType;

public class InvalidMemberTypeChangeException extends IllegalArgumentException {

    public InvalidMemberTypeChangeException(String message) {
        super(message);
    }

    public InvalidMemberTypeChangeException(String memberId, MemberType currentType, MemberType requestedType) {
        super("Member type is immutable after registration (FR-007 / ASSUMPTION-17): "
                + memberId + " cannot be changed from " + currentType + " to " + requestedType + ".");
    }
}
