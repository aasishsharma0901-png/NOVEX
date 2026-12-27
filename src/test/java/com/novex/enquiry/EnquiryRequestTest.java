package com.novex.enquiry;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class EnquiryRequestTest {

    private static final Validator VALIDATOR =
        Validation.buildDefaultValidatorFactory().getValidator();

    private static EnquiryRequest request(String name, String email, String company,
                                          String service, String budget, String message) {
        return new EnquiryRequest(name, email, company, service, budget, message);
    }

    private static EnquiryRequest valid() {
        return request("Test User", "test@example.com", "Acme", "Web Development",
            "Not sure yet", "I need a company website with a contact form.");
    }

    private static Set<String> invalidFields(EnquiryRequest r) {
        return VALIDATOR.validate(r).stream()
            .map(v -> v.getPropertyPath().toString())
            .collect(Collectors.toSet());
    }

    @Test
    void aCompleteRequestIsValid() {
        assertThat(invalidFields(valid())).isEmpty();
    }

    @Test
    void whitespaceAroundFieldsIsTrimmed() {
        EnquiryRequest r = request("  Test User  ", " test@example.com ", "  Acme ",
            " Web Development ", " Not sure yet ", "  I need a company website with a form.  ");
        assertThat(r.name()).isEqualTo("Test User");
        assertThat(r.email()).isEqualTo("test@example.com");
        assertThat(r.company()).isEqualTo("Acme");
        assertThat(invalidFields(r)).isEmpty();
    }

    @Test
    void aBlankCompanyBecomesNull() {
        EnquiryRequest r = request("Test User", "test@example.com", "   ", "Web Development",
            "Not sure yet", "I need a company website with a contact form.");
        assertThat(r.company()).isNull();
        assertThat(invalidFields(r)).isEmpty();
    }

    @Test
    void anEmailWithoutADomainSuffixIsRejected() {
        EnquiryRequest r = request("Test User", "a@b", null, "Web Development",
            "Not sure yet", "I need a company website with a contact form.");
        assertThat(invalidFields(r)).containsExactly("email");
    }

    @Test
    void aWhitespaceOnlyNameIsRejected() {
        EnquiryRequest r = request("     ", "test@example.com", null, "Web Development",
            "Not sure yet", "I need a company website with a contact form.");
        assertThat(invalidFields(r)).containsExactly("name");
    }

    @Test
    void aTooShortOrTooLongMessageIsRejected() {
        EnquiryRequest shortMsg = request("Test User", "test@example.com", null,
            "Web Development", "Not sure yet", "Too short");
        EnquiryRequest longMsg = request("Test User", "test@example.com", null,
            "Web Development", "Not sure yet", "x".repeat(2001));
        assertThat(invalidFields(shortMsg)).containsExactly("message");
        assertThat(invalidFields(longMsg)).containsExactly("message");
    }

    @Test
    void everyRequiredFieldIsReportedWhenMissing() {
        EnquiryRequest r = request(null, null, null, null, null, null);
        assertThat(invalidFields(r))
            .containsExactlyInAnyOrder("name", "email", "service", "budget", "message");
    }
}