/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Form-binding request DTO for desk checkout submission (LMS-007).
 */
package edu.adu.lms.circulation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CheckoutRequest {

    @NotBlank(message = "Member ID is required.")
    @Size(max = 32, message = "Member ID must not exceed 32 characters.")
    private String memberId;

    @NotBlank(message = "Copy barcode is required.")
    @Size(max = 32, message = "Copy barcode must not exceed 32 characters.")
    private String barcode;

    public CheckoutRequest() {
    }

    public CheckoutRequest(String memberId, String barcode) {
        this.memberId = memberId;
        this.barcode = barcode;
    }

    public String getMemberId() {
        return memberId;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
}
