package com.example.telegrambot.service;

import com.example.telegrambot.entity.NotificationTask;
import com.example.telegrambot.repository.NotificationTaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationTaskService {

    private static final Pattern REMINDER_PATTERN =
            Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final NotificationTaskRepository notificationTaskRepository;

    public NotificationTaskService(NotificationTaskRepository notificationTaskRepository) {
        this.notificationTaskRepository = notificationTaskRepository;
    }

    public Optional<NotificationTask> parseAndSave(String text, long chatId) {
        Matcher matcher = REMINDER_PATTERN.matcher(text.trim());
        if (!matcher.matches()) {
            return Optional.empty();
        }

        LocalDateTime notificationDatetime = LocalDateTime.parse(matcher.group(1), DATE_TIME_FORMATTER);
        String message = matcher.group(3).trim();

        NotificationTask task = new NotificationTask(chatId, message, notificationDatetime);
        return Optional.of(notificationTaskRepository.save(task));
    }

    public List<NotificationTask> findTasksForCurrentMinute() {
        LocalDateTime currentMinute = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        return notificationTaskRepository.findAllByNotificationDatetime(currentMinute);
    }

    public void delete(NotificationTask task) {
        notificationTaskRepository.delete(task);
    }
}
