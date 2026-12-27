package com.novex.enquiry;

import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull(message = "Please provide a status.") EnquiryStatus status) {}