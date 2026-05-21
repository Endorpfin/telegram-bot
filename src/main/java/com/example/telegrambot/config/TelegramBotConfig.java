package com.example.telegrambot.config;

import com.example.telegrambot.listener.TelegramBotUpdatesListener;
import com.pengrad.telegrambot.TelegramBot;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramBotConfig {

    @Bean
    public TelegramBot telegramBot(@Value("${telegram.bot.token}") String botToken,
                                     TelegramBotUpdatesListener updatesListener) {
        TelegramBot telegramBot = new TelegramBot(botToken);
        telegramBot.setUpdatesListener(updatesListener);
        return telegramBot;
    }
}
