/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Form backing DTO with Bean Validation for librarian member registration and updates (LMS-006).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MemberForm {

    public static final int MAX_MEMBER_ID_LENGTH = 32;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 150;
    public static final int MAX_DEPARTMENT_LENGTH = 120;

    @Size(max = MAX_MEMBER_ID_LENGTH, message = "Member ID must not exceed 32 characters.")
    private String memberId;

    @NotBlank(message = "First name is required.")
    @Size(max = MAX_NAME_LENGTH, message = "First name must not exceed 100 characters.")
    private String firstName;

    @NotBlank(message = "Last name is required.")
    @Size(max = MAX_NAME_LENGTH, message = "Last name must not exceed 100 characters.")
    private String lastName;

    @NotBlank(message = "Synthetic email is required.")
    @Size(max = MAX_EMAIL_LENGTH, message = "Email must not exceed 150 characters.")
    private String email;

    @NotNull(message = "Member type is required.")
    private MemberType memberType;

    @NotBlank(message = "Department is required.")
    @Size(max = MAX_DEPARTMENT_LENGTH, message = "Department must not exceed 120 characters.")
    private String department;

    public static MemberForm fromMember(Member member) {
        MemberForm form = new MemberForm();
        form.setMemberId(member.getMemberId());
        form.setFirstName(member.getFirstName());
        form.setLastName(member.getLastName());
        form.setEmail(member.getEmail());
        form.setMemberType(member.getMemberType());
        form.setDepartment(member.getDepartment());
        return form;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public MemberType getMemberType() {
        return memberType;
    }

    public void setMemberType(MemberType memberType) {
        this.memberType = memberType;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
