package com.example.telegrambot.listener;

import com.example.telegrambot.service.NotificationTaskService;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import com.pengrad.telegrambot.UpdatesListener;

import java.util.List;

@Component
public class TelegramBotUpdatesListener implements UpdatesListener {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    private static final String START_COMMAND = "/start";
    private static final String WELCOME_MESSAGE = """
            Привет! Я бот-напоминалка.

            Отправь мне сообщение в формате:
            01.01.2022 20:00 Сделать домашнюю работу

            В указанное время я пришлю тебе текст напоминания.
            """;
    private static final String TASK_SAVED_MESSAGE = "Напоминание успешно сохранено!";
    private static final String INVALID_FORMAT_MESSAGE = """
            Не удалось распознать напоминание.
            Используй формат: 01.01.2022 20:00 Текст напоминания
            """;

    private final TelegramBot telegramBot;
    private final NotificationTaskService notificationTaskService;

    public TelegramBotUpdatesListener(@Lazy TelegramBot telegramBot,
                                      NotificationTaskService notificationTaskService) {
        this.telegramBot = telegramBot;
        this.notificationTaskService = notificationTaskService;
    }

    @Override
    public int process(List<Update> updates) {
        for (Update update : updates) {
            try {
                if (update.message() == null || update.message().text() == null) {
                    continue;
                }

                String text = update.message().text().trim();
                long chatId = update.message().chat().id();
                log.info("Получено сообщение от chatId={}: {}", chatId, text);

                if (isStartCommand(text)) {
                    sendMessage(chatId, WELCOME_MESSAGE);
                    continue;
                }

                notificationTaskService.parseAndSave(text, chatId)
                        .ifPresentOrElse(
                                task -> sendMessage(chatId, TASK_SAVED_MESSAGE),
                                () -> sendMessage(chatId, INVALID_FORMAT_MESSAGE)
                        );
            } catch (Exception e) {
                log.error("Ошибка при обработке сообщения", e);
            }
        }

        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private static boolean isStartCommand(String text) {
        return START_COMMAND.equals(text) || text.startsWith(START_COMMAND + "@");
    }

    public void sendMessage(long chatId, String text) {
        SendResponse response = telegramBot.execute(new SendMessage(chatId, text));
        if (!response.isOk()) {
            throw new IllegalStateException("Failed to send message: " + response.description());
        }
    }
}
