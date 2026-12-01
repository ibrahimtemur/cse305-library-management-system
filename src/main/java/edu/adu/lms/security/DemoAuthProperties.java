/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Configuration properties for startup BCrypt synthetic demo password seeding (LMS-003, OPEN-05).
 */
package edu.adu.lms.security;

import edu.adu.lms.domain.enums.MemberType;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lms.auth.demo")
public class DemoAuthProperties {

    private boolean enabled = true;
    private String librarianPassword = "StaffPass2025!";
    private String studentPassword = "StudentPass2025!";
    private String academicStaffPassword = "FacultyPass2025!";
    private String administrativeStaffPassword = "AdminStaffPass2025!";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getLibrarianPassword() {
        return librarianPassword;
    }

    public void setLibrarianPassword(String librarianPassword) {
        this.librarianPassword = librarianPassword;
    }

    public String getStudentPassword() {
        return studentPassword;
    }

    public void setStudentPassword(String studentPassword) {
        this.studentPassword = studentPassword;
    }

    public String getAcademicStaffPassword() {
        return academicStaffPassword;
    }

    public void setAcademicStaffPassword(String academicStaffPassword) {
        this.academicStaffPassword = academicStaffPassword;
    }

    public String getAdministrativeStaffPassword() {
        return administrativeStaffPassword;
    }

    public void setAdministrativeStaffPassword(String administrativeStaffPassword) {
        this.administrativeStaffPassword = administrativeStaffPassword;
    }

    public String passwordFor(MemberType memberType) {
        if (memberType == null) {
            throw new IllegalArgumentException("MemberType must not be null");
        }
        return switch (memberType) {
            case STUDENT -> studentPassword;
            case ACADEMIC_STAFF -> academicStaffPassword;
            case ADMINISTRATIVE_STAFF -> administrativeStaffPassword;
        };
    }
}
