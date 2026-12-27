package com.novex.enquiry;

import java.util.Map;

public record EnquirySummary(long total, Map<EnquiryStatus, Long> byStatus) {}