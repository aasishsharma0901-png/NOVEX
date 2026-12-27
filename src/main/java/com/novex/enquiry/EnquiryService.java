package com.novex.enquiry;

import com.novex.common.NotFoundException;
import com.novex.common.RateLimiter;
import com.novex.common.TooManyRequestsException;
import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnquiryService {

    private static final int MAX_PER_HOUR = 5;
    private static final Duration WINDOW = Duration.ofHours(1);

    private final EnquiryRepository repo;
    private final ApplicationEventPublisher events;
    private final RateLimiter limiter;

    public EnquiryService(EnquiryRepository repo, ApplicationEventPublisher events, RateLimiter limiter) {
        this.repo = repo;
        this.events = events;
        this.limiter = limiter;
    }

    @Transactional
    public void submit(EnquiryRequest request, String clientIp) {
        String key = "enquiry:" + clientIp;
        if (limiter.isBlocked(key, MAX_PER_HOUR)) {
            throw new TooManyRequestsException(
                "Too many enquiries from this connection. Please try again later.");
        }
        limiter.hit(key, WINDOW);

        Enquiry saved = repo.save(new Enquiry(request.name(), request.email(), request.company(),
            request.service(), request.budget(), request.message()));

        // Delivered to the mail listener only after this transaction commits
        events.publishEvent(new EnquiryCreatedEvent(EnquiryResponse.from(saved)));
    }

    @Transactional(readOnly = true)
    public PageResponse<EnquiryResponse> list(EnquiryStatus status, String q, int page, int size) {
        Pageable pageable = PageRequest.of(
            Math.max(page, 0),
            Math.min(Math.max(size, 1), 50),
            Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<Enquiry> result = repo.findAll(EnquirySpecs.search(status, q), pageable);
        return PageResponse.of(result.map(EnquiryResponse::from));
    }

    @Transactional(readOnly = true)
    public EnquiryResponse get(Long id) {
        return EnquiryResponse.from(find(id));
    }

    @Transactional
    public EnquiryResponse updateStatus(Long id, EnquiryStatus status) {
        Enquiry enquiry = find(id);
        enquiry.setStatus(status);
        return EnquiryResponse.from(enquiry);
    }

    @Transactional
    public void delete(Long id) {
        repo.delete(find(id));
    }

    @Transactional(readOnly = true)
    public EnquirySummary summary() {
        Map<EnquiryStatus, Long> counts = new EnumMap<>(EnquiryStatus.class);
        long total = 0;
        for (EnquiryStatus s : EnquiryStatus.values()) {
            long n = repo.countByStatus(s);
            counts.put(s, n);
            total += n;
        }
        return new EnquirySummary(total, counts);
    }

    private Enquiry find(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Enquiry not found."));
    }
}