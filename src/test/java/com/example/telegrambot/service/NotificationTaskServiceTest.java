package com.example.telegrambot.service;

import com.example.telegrambot.entity.NotificationTask;
import com.example.telegrambot.repository.NotificationTaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationTaskServiceTest {

    @Mock
    private NotificationTaskRepository notificationTaskRepository;

    @InjectMocks
    private NotificationTaskService notificationTaskService;

    @Test
    void parseAndSave_validMessage_returnsSavedTask() {
        when(notificationTaskRepository.save(any(NotificationTask.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<NotificationTask> result = notificationTaskService.parseAndSave(
                "01.01.2022 20:00 Сделать домашнюю работу",
                12345L
        );

        assertTrue(result.isPresent());
        ArgumentCaptor<NotificationTask> captor = ArgumentCaptor.forClass(NotificationTask.class);
        verify(notificationTaskRepository).save(captor.capture());

        NotificationTask task = captor.getValue();
        assertEquals(12345L, task.getChatId());
        assertEquals("Сделать домашнюю работу", task.getMessage());
        assertEquals(LocalDateTime.of(2022, 1, 1, 20, 0), task.getNotificationDatetime());
    }

    @Test
    void parseAndSave_invalidMessage_returnsEmpty() {
        Optional<NotificationTask> result = notificationTaskService.parseAndSave("invalid text", 1L);
        assertTrue(result.isEmpty());
    }
}
