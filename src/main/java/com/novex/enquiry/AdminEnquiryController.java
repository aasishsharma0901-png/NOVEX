package com.novex.enquiry;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/enquiries")
public class AdminEnquiryController {

    private final EnquiryService service;

    public AdminEnquiryController(EnquiryService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<EnquiryResponse> list(
            @RequestParam(required = false) EnquiryStatus status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.list(status, q, page, size);
    }

    @GetMapping("/summary")
    public EnquirySummary summary() {
        return service.summary();
    }

    @GetMapping("/{id}")
    public EnquiryResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PatchMapping("/{id}/status")
    public EnquiryResponse updateStatus(@PathVariable Long id,
                                        @Valid @RequestBody StatusUpdateRequest body) {
        return service.updateStatus(id, body.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}