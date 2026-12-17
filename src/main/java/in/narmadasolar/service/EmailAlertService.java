package in.narmadasolar.service;

import in.narmadasolar.model.Enquiry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailAlertService {

    private static final Logger log = LoggerFactory.getLogger(EmailAlertService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String notifyEmail;
    private final String mailFrom;
    private final String mailHost;

    public EmailAlertService(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.admin.notify-email:}") String notifyEmail,
            @Value("${app.mail.from:no-reply@narmadasolar.example}") String mailFrom,
            @Value("${spring.mail.host:}") String mailHost
    ) {
        this.mailSenderProvider = mailSenderProvider;
        this.notifyEmail = notifyEmail;
        this.mailFrom = mailFrom;
        this.mailHost = mailHost;
    }

    @Async
    public void sendNewEnquiryAlert(Enquiry enquiry) {
        if (notifyEmail == null || notifyEmail.isBlank() || mailHost == null || mailHost.isBlank()) {
            log.info("New enquiry {} from {} ({}, {}) — SMTP not configured; skipping email alert.",
                    enquiry.getReferenceNumber(), enquiry.getCustomerName(), enquiry.getDistrict(), enquiry.getMobile());
            return;
        }
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) {
            log.warn("JavaMailSender unavailable; skipped email alert for {}", enquiry.getReferenceNumber());
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(notifyEmail);
            msg.setSubject("New Solar Enquiry: " + enquiry.getReferenceNumber() + " (" + enquiry.getDistrict() + ")");
            msg.setText("""
                    New Rooftop Solar Site-Visit Enquiry Received

                    Reference: %s
                    Name: %s
                    Mobile: %s
                    Location: %s, %s - %s
                    Monthly Bill: %s
                    Roof Type: %s
                    Preferred Visit Date: %s
                    Message: %s
                    """.formatted(
                    enquiry.getReferenceNumber(),
                    enquiry.getCustomerName(),
                    enquiry.getMobile(),
                    enquiry.getCityOrVillage(),
                    enquiry.getDistrict(),
                    enquiry.getPincode(),
                    enquiry.getMonthlyBillInr() != null ? "₹" + enquiry.getMonthlyBillInr() : "Not shared",
                    enquiry.getRoofType(),
                    enquiry.getPreferredVisitDate() != null ? enquiry.getPreferredVisitDate().toString() : "Flexible",
                    enquiry.getMessage() != null ? enquiry.getMessage() : "-"
            ));
            sender.send(msg);
            log.info("Sent email alert for enquiry {}", enquiry.getReferenceNumber());
        } catch (Exception ex) {
            log.error("Failed to send email alert for enquiry {}: {}", enquiry.getReferenceNumber(), ex.getMessage());
        }
    }
}
