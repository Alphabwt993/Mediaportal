-- Создание таблицы статей
CREATE TABLE articles (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    text TEXT NOT NULL,
    author VARCHAR(255) NOT NULL,
    publication_date TIMESTAMP NOT NULL
);

-- Создание таблицы видео
CREATE TABLE videos (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    url VARCHAR(255) NOT NULL,
    duration INTEGER NOT NULL
);

-- Создание таблицы подкастов
CREATE TABLE podcasts (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL
);

-- Создание таблицы эпизодов
CREATE TABLE episodes (
    id BIGSERIAL PRIMARY KEY,
    number INTEGER NOT NULL,
    title VARCHAR(255) NOT NULL,
    audio_url VARCHAR(255) NOT NULL,
    duration INTEGER NOT NULL,
    podcast_id BIGINT NOT NULL,
    CONSTRAINT fk_episode_podcast FOREIGN KEY (podcast_id) REFERENCES podcasts (id) ON DELETE CASCADE
);
