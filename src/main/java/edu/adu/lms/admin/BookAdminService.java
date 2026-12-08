/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Application service for librarian Book CRUD and safe delete guard (LMS-005).
 */
package edu.adu.lms.admin;

import edu.adu.lms.domain.Book;
import org.springframework.stereotype.Service;

@Service
public class BookAdminService {

    public Book create(BookForm form) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public Book update(String isbn13, BookForm form) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public void delete(String isbn13) {
        throw new UnsupportedOperationException("Not implemented");
    }

    public Book getBookOrThrow(String isbn13) {
        throw new UnsupportedOperationException("Not implemented");
    }
}
