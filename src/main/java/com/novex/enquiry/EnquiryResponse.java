package com.novex.enquiry;

import java.time.Instant;

public record EnquiryResponse(Long id, String name, String email, String company, String service,
                              String budget, String message, EnquiryStatus status,
                              Instant createdAt, Instant updatedAt) {

    public static EnquiryResponse from(Enquiry e) {
        return new EnquiryResponse(e.getId(), e.getName(), e.getEmail(), e.getCompany(),
            e.getService(), e.getBudget(), e.getMessage(), e.getStatus(),
            e.getCreatedAt(), e.getUpdatedAt());
    }
}