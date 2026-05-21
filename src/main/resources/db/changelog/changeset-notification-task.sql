--liquibase formatted sql

--changeset coursework:create-notification-task-table
CREATE TABLE notification_task (
    id                      BIGSERIAL PRIMARY KEY,
    chat_id                 BIGINT       NOT NULL,
    message                 TEXT         NOT NULL,
    notification_datetime   TIMESTAMP    NOT NULL
);
