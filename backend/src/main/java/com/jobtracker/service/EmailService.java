package com.jobtracker.service;

import com.jobtracker.model.Application;
import com.jobtracker.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final ApplicationRepository applicationRepository;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    public void sendFollowUpReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Application> apps = applicationRepository.findByFollowUpDate(tomorrow);

        for (Application app : apps) {
            try {
                sendEmail(
                    app.getUser().getEmail(),
                    "Job Follow-up Reminder",
                    String.format(
                        "Reminder: Follow up with %s for %s role applied on %s.\n\n" +
                        "Status: %s\n" +
                        "Notes: %s\n\n" +
                        "Good luck with your application!\n" +
                        "- Job Tracker AI",
                        app.getCompanyName(),
                        app.getJobRole(),
                        app.getApplicationDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")),
                        app.getStatus(),
                        app.getNotes() != null ? app.getNotes() : "N/A"
                    )
                );
                log.info("Sent follow-up reminder for {} to {}", app.getCompanyName(), app.getUser().getEmail());
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", app.getUser().getEmail(), e.getMessage());
            }
        }
    }

    public void sendInterviewReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Application> interviews = applicationRepository.findUpcomingInterviews(tomorrow);

        for (Application app : interviews) {
            try {
                sendEmail(
                    app.getUser().getEmail(),
                    "Upcoming Interview Reminder",
                    String.format(
                        "Reminder: You have an interview scheduled with %s for the %s role.\n\n" +
                        "Date: %s\n" +
                        "Location: %s\n" +
                        "Notes: %s\n\n" +
                        "Prepare well and good luck!\n" +
                        "- Job Tracker AI",
                        app.getCompanyName(),
                        app.getJobRole(),
                        app.getFollowUpDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")),
                        app.getLocation() != null ? app.getLocation() : "N/A",
                        app.getNotes() != null ? app.getNotes() : "N/A"
                    )
                );
                log.info("Sent interview reminder for {} to {}", app.getCompanyName(), app.getUser().getEmail());
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", app.getUser().getEmail(), e.getMessage());
            }
        }
    }

    private void sendEmail(String to, String subject, String body) {
        if (fromEmail == null || fromEmail.isBlank()) {
            log.warn("Email not configured. Skipping email to {} with subject: {}", to, subject);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
