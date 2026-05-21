# Telegram Bot — курсовая работа

Бот принимает сообщения вида `01.01.2022 20:00 Сделать домашнюю работу` и отправляет напоминание в указанное время.

## Реализованный функционал

- обработка команды `/start` (в том числе `/start@username_bot`);
- таблица `notification_task` в PostgreSQL (миграция Liquibase);
- Entity, Repository, сервис парсинга сообщений (regex + `LocalDateTime`);
- планировщик (`0 0/1 * * * *`) и отправка напоминаний в Telegram;
- сброс webhook при старте (long polling).

## Требования

- Java 17+
- PostgreSQL
- Maven (или `mvnw` / `mvnw.cmd` из проекта)
- Токен Telegram-бота от [@BotFather](https://t.me/BotFather)

## Быстрый запуск для проверяющего

### 1. Клонировать репозиторий

```bash
git clone https://github.com/Endorpfin/telegram-bot.git
cd telegram-bot
```

### 2. Создать базу данных

Выполните `init-db.sql` от имени пользователя `postgres` (pgAdmin или psql).

Будут созданы:

- база `telegram_bot`;
- пользователь `telegram_user` / пароль `telegram_pass`.

### 3. Указать токен бота

Скопируйте пример локального конфига:

```bash
cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
```

Откройте `application-local.properties` и вставьте токен:

```properties
telegram.bot.token=ВАШ_ТОКЕН_ОТ_BOTFATHER
```

Файл `application-local.properties` не коммитится в Git.

### 4. Запустить приложение

Windows:

```bash
mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Или запустите `TelegramBotApplication` в IntelliJ IDEA.

В логах должны появиться строки:

- `Telegram-бот запущен: @имя_бота`
- `Webhook сброшен, бот слушает сообщения через long polling`
- `Started TelegramBotApplication`

### 5. Проверить в Telegram

| Действие | Ожидаемый результат |
|----------|---------------------|
| `/start` | Приветственное сообщение |
| `21.05.2026 18:53 Тест` (время +2–3 мин от текущего) | «Напоминание успешно сохранено!» |
| Ожидание до указанного времени | Бот присылает текст «Тест» |

Формат напоминания: `дд.мм.гггг чч:мм Текст`.

## Тесты

```bash
mvnw.cmd test
```

## Структура проекта

- `TelegramBotApplication` — точка входа
- `TelegramBotUpdatesListener` — обработка сообщений
- `NotificationTaskService` — парсинг и сохранение
- `NotificationScheduler` — отправка по расписанию
- `src/main/resources/db/changelog/` — Liquibase-миграции

## Примечание

Если при старте ошибка подключения к `api.telegram.org`, проверьте доступ к Telegram API (в некоторых сетях нужен VPN). Для проверки по ссылке на GitHub достаточно стандартного доступа к `api.telegram.org` у проверяющего.
