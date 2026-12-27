package com.novex.enquiry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.novex.common.NotFoundException;
import com.novex.common.RateLimiter;
import com.novex.common.TooManyRequestsException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class EnquiryServiceTest {

    @Mock EnquiryRepository repo;
    @Mock ApplicationEventPublisher events;

    private EnquiryService service;

    @BeforeEach
    void setUp() {
        service = new EnquiryService(repo, events, new RateLimiter());
    }

    private static EnquiryRequest request() {
        return new EnquiryRequest("Test User", "test@example.com", "Acme", "Web Development",
            "Not sure yet", "I need a company website with a contact form.");
    }

    @Test
    void submitSavesTheEnquiryAndPublishesAnEvent() {
        when(repo.save(any(Enquiry.class))).thenAnswer(inv -> inv.getArgument(0));

        service.submit(request(), "1.1.1.1");

        verify(repo).save(any(Enquiry.class));
        verify(events).publishEvent(any(EnquiryCreatedEvent.class));
    }

    @Test
    void theSixthSubmissionFromOneIpIsRejected() {
        when(repo.save(any(Enquiry.class))).thenAnswer(inv -> inv.getArgument(0));

        for (int i = 0; i < 5; i++) service.submit(request(), "2.2.2.2");

        assertThatThrownBy(() -> service.submit(request(), "2.2.2.2"))
            .isInstanceOf(TooManyRequestsException.class);
        verify(repo, times(5)).save(any(Enquiry.class));
    }

    @Test
    void differentIpsAreLimitedSeparately() {
        when(repo.save(any(Enquiry.class))).thenAnswer(inv -> inv.getArgument(0));

        for (int i = 0; i < 5; i++) service.submit(request(), "3.3.3.3");
        service.submit(request(), "4.4.4.4");

        verify(repo, times(6)).save(any(Enquiry.class));
    }

    @Test
    void updateStatusChangesTheStatus() {
        Enquiry enquiry = new Enquiry("Test User", "test@example.com", null, "Web Development",
            "Not sure yet", "I need a company website with a contact form.");
        when(repo.findById(1L)).thenReturn(Optional.of(enquiry));

        EnquiryResponse result = service.updateStatus(1L, EnquiryStatus.CLOSED);

        assertThat(result.status()).isEqualTo(EnquiryStatus.CLOSED);
    }

    @Test
    void asMissingEnquiryIsReportedAsNotFound() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L)).isInstanceOf(NotFoundException.class);
    }
}