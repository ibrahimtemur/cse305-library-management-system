/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Form backing bean for barcode-only desk return submission (LMS-010).
 */
package edu.adu.lms.circulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ReturnRequest {

    @NotBlank(message = "Copy barcode is required.")
    @Size(max = 32, message = "Copy barcode must be at most 32 characters.")
    private String barcode;

    public ReturnRequest() {
    }

    public ReturnRequest(String barcode) {
        this.barcode = barcode;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
}
