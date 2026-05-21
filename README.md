# Telegram Bot — курсовая работа

Бот принимает сообщения вида `01.01.2022 20:00 Сделать домашнюю работу` и отправляет напоминание в указанное время.

## Требования

- Java 17
- PostgreSQL
- Токен Telegram-бота от [@BotFather](https://t.me/BotFather)

## Настройка

### 1. База данных

Выполните скрипт `init-db.sql` от имени пользователя `postgres` (pgAdmin или psql).

### 2. Токен бота

Создайте файл `src/main/resources/application-local.properties` (он в `.gitignore`):

```properties
telegram.bot.token=ВАШ_ТОКЕН_ОТ_BOTFATHER
```

Либо задайте переменную окружения `TELEGRAM_BOT_TOKEN`.

### 3. Запуск

```bash
mvnw spring-boot:run
```

Или запустите `TelegramBotApplication` в IntelliJ IDEA.

## Проверка функционала

| Действие | Ожидаемый результат |
|----------|---------------------|
| `/start` | Приветственное сообщение |
| `21.05.2026 18:30 Тест` | «Напоминание успешно сохранено!» |
| Ожидание до указанного времени | Бот присылает текст «Тест» |

## Реализованные задачи

- Обработка `/start`
- Таблица `notification_task` (Liquibase)
- Entity, Repository, парсинг сообщений (regex + `LocalDateTime`)
- Scheduler (`0 0/1 * * * *`) + рассылка уведомлений
