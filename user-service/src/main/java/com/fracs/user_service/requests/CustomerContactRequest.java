package com.fracs.user_service.requests;

import java.util.concurrent.atomic.AtomicInteger;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerContactRequest {

    private static final AtomicInteger contactCounter = new AtomicInteger(1);

    @Size(max = 100, message = "Contact name must not exceed 100 characters")
    private String contactName;

    @Email(message = "Invalid contact email format")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String contactEmail;

    @Pattern(regexp = "^[0-9]{10,15}$", message = "Contact phone must be 10 to 15 digits")
    private String contactPhone;

    @Size(max = 100, message = "Position must not exceed 100 characters")
    private String position;

    /**
     * Sets the contact name. If the provided name is null or empty,
     * automatically generates a name like "contact 1", "contact 2", etc.
     */
    public void setContactName(String contactName) {
        if (contactName == null || contactName.trim().isEmpty()) {
            this.contactName = "contact " + contactCounter.getAndIncrement();
        } else {
            this.contactName = contactName;
        }
    }

    /**
     * Ensures contact name is generated if null during object creation
     */
    public void ensureContactName() {
        if (this.contactName == null || this.contactName.trim().isEmpty()) {
            this.contactName = "contact " + contactCounter.getAndIncrement();
        }
    }
}
