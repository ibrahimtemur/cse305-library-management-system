/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Exception thrown when a requested ISBN-13 does not exist in the catalog (HTTP 404).
 */
package edu.adu.lms.catalog;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(String isbn13) {
        super("Book not found for ISBN-13: " + isbn13);
    }
}
