package com.jobtracker.scheduler;

import com.jobtracker.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderScheduler {

    private final EmailService emailService;

    /**
     * Run daily at 8:00 AM to send follow-up reminders
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void sendFollowUpReminders() {
        log.info("Running daily follow-up reminder job...");
        emailService.sendFollowUpReminders();
        log.info("Follow-up reminder job completed.");
    }

    /**
     * Run daily at 7:00 AM to send interview reminders
     */
    @Scheduled(cron = "0 0 7 * * *")
    public void sendInterviewReminders() {
        log.info("Running daily interview reminder job...");
        emailService.sendInterviewReminders();
        log.info("Interview reminder job completed.");
    }
}
