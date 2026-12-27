package com.novex.enquiry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnquiryRequest(
    @NotBlank(message = "Please enter your full name.")
    @Size(min = 2, max = 100, message = "Your name must be between 2 and 100 characters.")
    String name,

    @NotBlank(message = "Please enter your email address.")
    @Size(max = 150, message = "That email address is too long.")
    @Pattern(regexp = "^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$",
             message = "Enter a valid email address, like name@company.com.")
    String email,

    @Size(max = 100, message = "Please keep the company name under 100 characters.")
    String company,

    @NotBlank(message = "Please choose the service you need.")
    @Size(max = 100, message = "That service name is too long.")
    String service,

    @NotBlank(message = "Please choose a budget range.")
    @Size(max = 50, message = "That budget value is too long.")
    String budget,

    @NotBlank(message = "Please describe your project.")
    @Size(min = 20, max = 2000, message = "Please describe your project in 20 to 2000 characters.")
    String message) {

    /** Trims input before validation runs; an empty company becomes null. */
    public EnquiryRequest {
        name = strip(name);
        email = strip(email);
        company = (company == null || company.isBlank()) ? null : company.strip();
        service = strip(service);
        budget = strip(budget);
        message = strip(message);
    }

    private static String strip(String v) {
        return v == null ? null : v.strip();
    }
}