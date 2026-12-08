/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Exception thrown when a requested physical copy barcode does not exist (HTTP 404, LMS-005).
 */
package edu.adu.lms.admin;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CopyNotFoundException extends RuntimeException {

    public CopyNotFoundException(String barcode) {
        super("Physical copy not found for barcode: " + barcode);
    }
}
