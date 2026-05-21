package com.example.telegrambot.config;

import com.example.telegrambot.listener.TelegramBotUpdatesListener;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.request.DeleteWebhook;
import com.pengrad.telegrambot.request.GetMe;
import com.pengrad.telegrambot.response.GetMeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramBotConfig {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotConfig.class);

    @Bean
    public TelegramBot telegramBot(@Value("${telegram.bot.token}") String botToken,
                                     TelegramBotUpdatesListener updatesListener) {
        if (botToken == null || botToken.isBlank() || "YOUR_BOT_TOKEN_HERE".equals(botToken)) {
            throw new IllegalStateException(
                    "Укажите токен в application-local.properties или переменной TELEGRAM_BOT_TOKEN");
        }

        TelegramBot telegramBot = new TelegramBot(botToken);
        GetMeResponse getMeResponse = telegramBot.execute(new GetMe());
        if (!getMeResponse.isOk()) {
            throw new IllegalStateException("Неверный токен бота: " + getMeResponse.description());
        }

        User botUser = getMeResponse.user();
        log.info("Telegram-бот запущен: @{} (id={})", botUser.username(), botUser.id());

        var deleteWebhookResponse = telegramBot.execute(new DeleteWebhook());
        if (!deleteWebhookResponse.isOk()) {
            log.warn("Не удалось сбросить webhook: {}", deleteWebhookResponse.description());
        } else {
            log.info("Webhook сброшен, бот слушает сообщения через long polling");
        }

        telegramBot.setUpdatesListener(updatesListener);
        return telegramBot;
    }
}
