package com.example.repairshop.service;

import com.example.repairshop.domain.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class LoggingMailService implements MailService {

    private static final Logger log = LoggerFactory.getLogger(LoggingMailService.class);

    private final JavaMailSender mailSender;
    private final String to;

    public LoggingMailService(JavaMailSender mailSender,
                              @Value("${app.alerts.to:admin@example.com}") String to) {
        this.mailSender = mailSender;
        this.to = to;
    }

    @Override
    public void sendLowStockAlert(Part part) {
        String subject = "Low stock alert: " + part.getSku();
        String body = "Part " + part.getName() + " (" + part.getSku() + ") has quantity " + part.getQuantityOnHand()
                + " at/below reorder level " + part.getReorderLevel() + ".";
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            log.info("Low-stock email sent: {}", subject);
        } catch (Exception e) {
            log.warn("Failed sending email; logging instead. {} - {}", subject, body);
        }
    }
}
