package com.example.telegrambot.scheduler;

import com.example.telegrambot.entity.NotificationTask;
import com.example.telegrambot.listener.TelegramBotUpdatesListener;
import com.example.telegrambot.service.NotificationTaskService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationScheduler {

    private final NotificationTaskService notificationTaskService;
    private final TelegramBotUpdatesListener telegramBotUpdatesListener;

    public NotificationScheduler(NotificationTaskService notificationTaskService,
                                   TelegramBotUpdatesListener telegramBotUpdatesListener) {
        this.notificationTaskService = notificationTaskService;
        this.telegramBotUpdatesListener = telegramBotUpdatesListener;
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void sendScheduledNotifications() {
        List<NotificationTask> tasks = notificationTaskService.findTasksForCurrentMinute();

        for (NotificationTask task : tasks) {
            telegramBotUpdatesListener.sendMessage(task.getChatId(), task.getMessage());
            notificationTaskService.delete(task);
        }
    }
}
