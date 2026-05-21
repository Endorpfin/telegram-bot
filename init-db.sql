-- Выполнить в psql от имени суперпользователя (postgres)

CREATE DATABASE telegram_bot;

CREATE USER telegram_user WITH PASSWORD 'telegram_pass';

GRANT ALL PRIVILEGES ON DATABASE telegram_bot TO telegram_user;

\c telegram_bot

GRANT ALL ON SCHEMA public TO telegram_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO telegram_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO telegram_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO telegram_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO telegram_user;
