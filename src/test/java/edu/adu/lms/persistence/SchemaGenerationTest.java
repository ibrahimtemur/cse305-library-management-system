/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Verifies H2 schema generation for the 7 HW01 domain tables and columns.
 */
package edu.adu.lms.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class SchemaGenerationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("H2 generates all 7 domain tables and element collection tables")
    void allDomainTablesExistInH2Schema() {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC'",
                String.class
        );

        assertThat(tables).contains(
                "BOOKS",
                "BOOK_AUTHORS",
                "BOOK_SUBJECTS",
                "BOOK_COPIES",
                "MEMBERS",
                "LIBRARIANS",
                "LOANS",
                "FINES",
                "RESERVATIONS"
        );
    }

    @Test
    @DisplayName("Generated columns match HW01 attributes, transient omission, and FK structure")
    void generatedColumnsMatchDomainModel() {
        assertThat(columnsOf("BOOKS")).contains(
                "ID", "ISBN13", "TITLE", "SUBTITLE", "PUBLISHER", "FIRST_PUBLISH_YEAR",
                "CATEGORY", "PAGE_COUNT", "COVER_ID", "COVER_URL", "OPEN_LIBRARY_WORK_KEY", "REFERENCE_ONLY"
        );
        assertThat(columnsOf("BOOK_AUTHORS")).contains("BOOK_ID", "AUTHOR_ORDER", "AUTHOR");
        assertThat(columnsOf("BOOK_SUBJECTS")).contains("BOOK_ID", "SUBJECT_ORDER", "SUBJECT");

        assertThat(columnsOf("BOOK_COPIES")).contains("ID", "BARCODE", "STATUS", "BOOK_ID");

        assertThat(columnsOf("MEMBERS")).contains(
                "ID", "MEMBER_ID", "FIRST_NAME", "LAST_NAME", "EMAIL",
                "MEMBER_TYPE", "STATUS", "DEPARTMENT", "REGISTERED_ON"
        );

        assertThat(columnsOf("LIBRARIANS")).contains(
                "ID", "USERNAME", "DISPLAY_NAME", "EMAIL", "ROLE"
        );

        List<String> loanColumns = columnsOf("LOANS");
        assertThat(loanColumns).contains(
                "ID", "LOAN_ID", "MEMBER_ID", "BOOK_COPY_ID", "CHECKOUT_DATE", "DUE_DATE",
                "RETURN_DATE", "STATUS", "RENEWAL_COUNT", "RENEWED_ON", "LOST_REPORTED_ON",
                "APPRAISED_VALUE", "ACTIVE_COPY_BARCODE"
        );
        assertThat(loanColumns).doesNotContain("COMPENSATION_AMOUNT");

        List<String> fineColumns = columnsOf("FINES");
        assertThat(fineColumns).contains(
                "ID", "FINE_ID", "LOAN_ID", "SETTLED_BY_LIBRARIAN_ID", "OVERDUE_DAYS",
                "AMOUNT", "CURRENCY", "STATUS", "ASSESSED_ON", "SETTLED_ON"
        );
        assertThat(fineColumns).doesNotContain("MEMBER_ID");

        assertThat(columnsOf("RESERVATIONS")).contains(
                "ID", "RESERVATION_ID", "MEMBER_ID", "BOOK_ID", "READY_COPY_ID",
                "QUEUE_POSITION", "STATUS", "CREATED_ON", "READY_ON", "HOLD_UNTIL"
        );
    }

    private List<String> columnsOf(String tableName) {
        return jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS "
                        + "WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME = ?",
                String.class,
                tableName
        );
    }
}
