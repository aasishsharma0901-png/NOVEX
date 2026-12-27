package com.novex.mail;

import com.novex.config.AppProperties;
import com.novex.enquiry.EnquiryCreatedEvent;
import com.novex.enquiry.EnquiryResponse;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EnquiryNotifier {

    private static final Logger log = LoggerFactory.getLogger(EnquiryNotifier.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final ResendClient resend;
    private final AppProperties props;

    public EnquiryNotifier(ObjectProvider<JavaMailSender> mailSender, ResendClient resend,
                           AppProperties props) {
        this.mailSender = mailSender;
        this.resend = resend;
        this.props = props;
    }

    /** Runs in a background thread, and only after the enquiry is committed to the database. */
    @Async
    @TransactionalEventListener
    public void onEnquiryCreated(EnquiryCreatedEvent event) {
        EnquiryResponse e = event.enquiry();
        AppProperties.Mail mail = props.mail();
        List<String> to = recipients(mail.to());

        if (!mail.enabled() || to.isEmpty()) {
            log.info("Email notification skipped for enquiry {} (mail disabled or no recipient)", e.id());
            return;
        }

        String subject = oneLine("New enquiry from " + e.name() + " (" + e.service() + ")");
        String body = """
            New website enquiry #%d

            Name:    %s
            Email:   %s
            Company: %s
            Service: %s
            Budget:  %s

            Message:
            %s
            """.formatted(e.id(), e.name(), e.email(),
                e.company() == null ? "-" : e.company(), e.service(), e.budget(), e.message());

        try {
            boolean useResend = "resend".equalsIgnoreCase(mail.provider());
            if (useResend) {
                resend.send(mail.from(), to, e.email(), subject, body);
            } else {
                sendBySmtp(mail.from(), to, e.email(), subject, body);
            }
            log.info("Email notification sent for enquiry {} ({})", e.id(), useResend ? "resend" : "smtp");
        } catch (Exception ex) {
            // The enquiry is already saved, so a mail failure must never lose it
            log.error("Could not send email notification for enquiry {}", e.id(), ex);
        }
    }

    private void sendBySmtp(String from, List<String> to, String replyTo, String subject, String body) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            throw new IllegalStateException("SMTP is not configured");
        }
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to.toArray(String[]::new));
        msg.setReplyTo(replyTo);
        msg.setSubject(subject);
        msg.setText(body);
        sender.send(msg);
    }

    private static List<String> recipients(String csv) {
        if (csv == null) return List.of();
        return Arrays.stream(csv.split(",")).map(String::strip).filter(s -> !s.isEmpty()).toList();
    }

    /** Removes line breaks so user input cannot inject extra email headers. */
    private static String oneLine(String s) {
        return s.replaceAll("[\\r\\n]+", " ");
    }
}