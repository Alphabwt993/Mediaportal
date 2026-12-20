# Система управления контентом для мультиформатного медиапортала

Бэкенд-приложение для управления статьями, видео и подкастами, разработанное на Spring Boot. Проект включает работу с PostgreSQL (JPA/Hibernate и миграции Flyway), кеширование и сбор статистики через Redis, полную контейнеризацию, документацию OpenAPI и автоматические тесты.

## 🛠 Стек технологий

- **Язык:** Java 21
- **Фреймворк:** Spring Boot 4.0.10 (Spring Web MVC, Spring Data JPA, Spring Cache)
- **База данных:** PostgreSQL 15
- **Миграции:** Flyway
- **Кеш и статистика:** Redis 7
- **Документация API:** Springdoc OpenAPI 3.2.1 (Swagger UI)
- **Сборка:** Gradle (wrapper)
- **Контейнеризация:** Docker, Docker Compose
- **Тестирование:** JUnit 5, Mockito, H2 (для тестов)

## 📋 Требования к окружению

- **Docker** (Docker Desktop для Windows/macOS или Docker Engine для Linux) и **Docker Compose v2** (`docker compose ...`).
- **Java 21** — только если вы хотите запускать сборку/тесты локально (`./gradlew build`, `./gradlew test`). Для запуска через Docker Java на хосте не нужна.
- Свободные порты: **8080** (приложение), **5432** (PostgreSQL), **6379** (Redis). Если порты заняты — измените проброс в `docker-compose.yml`.

## 🚀 Запуск проекта

1. Откройте терминал в корне проекта.
2. Соберите и запустите все сервисы (приложение, PostgreSQL, Redis):

```
bash

docker compose up --build -d
```
3. Дождитесь старта приложения — в логах появится `Started MediaportalApplication`:
```
bash

docker compose logs -f app
```
При первом запуске Flyway автоматически применит миграцию `V1__create_tables.sql` к пустой базе.

## 🛑 Остановка проекта
Чтобы остановить контейнеры и очистить ресурсы, выполните:

```
bash

docker compose down
```
Чтобы дополнительно удалить данные PostgreSQL/Redis (volume), используйте:
```
bash

docker compose down -v.
```
## 🔗 Адреса приложения

* **API приложения:** http://localhost:8080

* **Swagger UI:** http://localhost:8080/swagger-ui/index.html

* **OpenAPI JSON:** http://localhost:8080/v3/api-docs

* **PostgreSQL:** `localhost:5432` (база `mediaportal_db`)

* **Redis:** `localhost:6379`

## 🧪 Тестирование

В проекте реализованы модульные тесты (для сервисного слоя) и интеграционные тесты (для API).
Для запуска тестов локально (без Docker) используется встроенная база H2.

Выполните в терминале:

```
bash

./gradlew test
```
Тесты используют H2 и не требуют запущенных PostgreSQL/Redis.

## 📝 Демонстрационный сценарий

Для проверки работоспособности API вы можете использовать **Swagger UI** или приложенную **Postman-коллекцию** `MediaportalAPI_postman_collection.json`
(импортируйте её в Postman: File → Import).

### 1. Cтатьи (Articles)
**Создание:** Отправьте `POST /api/articles` с JSON:

```
json

{
  "title": "Первая статья",
  "text": "Текст для проверки работы API",
  "author": "Иван Иванов",
  "publicationDate": "2026-12-06T12:00:00"
}
```
**Чтение:** `GET /api/articles` (список), `GET /api/articles/{id}` (вставьте полученный ID).

**Обновление:** `PUT /api/articles/{id}` с новыми данными.

**Удаление:** `DELETE /api/articles/{id}`.

### 2. Видео (Videos)
**Создание:** Отправьте `POST /api/videos` с JSON:
```
json

{
"title": "Обзор проекта",
"url": "https://example.com/video.mp4",
"duration": 120
}
```
**Чтение:** `GET /api/videos`, `GET /api/videos/{id}`.

**Обновление:** `PUT /api/videos/{id}`.

**Удаление:** `DELETE /api/videos/{id}`.

### 3. Подкасты и эпизоды (Podcasts & Episodes)

**Создание:** Отправьте `POST /api/podcasts` с JSON (подкаст создается вместе с эпизодом):

```
json

{
  "title": "Мой подкаст",
  "episodes": [
    {
      "number": 1,
      "title": "Введение",
      "audioUrl": "https://example.com/audio1.mp3",
      "duration": 1800
    }
  ]
}
```
**Чтение:** `GET /api/podcasts`, `GET /api/podcasts/{id}`. 

**Обновление:** `PUT /api/podcasts/{id}` с новыми данными.

**Удаление:** `DELETE /api/podcasts/{id}` (эпизоды удаляются каскадно).

**Добавление эпизода в существующий подкаст:** Отправьте `POST /api/podcasts/{id}/episodes`:
```
json

{
  "number": 2,
  "title": "Второй эпизод",
  "audioUrl": "https://example.com/audio2.mp3",
  "duration": 900
}
```
### 4. Redis: кеширование и рейтинг популярного контента
В проекте реализован сбор статистики просмотров и кеширование.

* **Кеш:** `GET /api/podcasts/{id}` (и `GET /api/articles/{id}`) кешируется через `@Cacheable`. Повторные запросы отдают данные из Redis без SQL. После `POST/PUT/DELETE` и добавления эпизода кеш сбрасывается (`@CacheEvict`), поэтому `GET` сразу возвращает актуальные данные.

* **Статистика просмотров:** каждый `GET` контента увеличивает счётчик в Redis Sorted Set (`ZINCRBY` по ключу `popular_content`, member вида `article:1`, `podcast:2`, `video:1`).

* **Топ-10:** `GET /api/analytics/top` возвращает топ-10 материалов по просмотрам.

* **Пример:** выполните несколько раз `GET /api/podcasts/{id}`, затем `GET /api/analytics/top`:
```
json

[
  { "value": "podcast:2", "score": 5.0 }
]
```

## 📂 Структура проекта

| Слой / компонент | Путь | Назначение |
|---|---|---|
| Точка входа | `src/main/java/ru/project/mediaportal/MediaportalApplication.java` | Запуск Spring Boot |
| Контроллеры | `.../controller/` | REST API: `ArticleController`, `VideoController`, `PodcastController`, `AnalyticsController` |
| Сервисы | `.../service/` | Бизнес-логика, кеш, аналитика |
| Репозитории | `.../repository/` | Spring Data JPA |
| Сущности | `.../entity/` | `Article`, `Video`, `Podcast`, `Episode` |
| DTO | `.../dto/` | Запросы/ответы API |
| Обработка ошибок | `.../exception/` | `GlobalExceptionHandler`, `ErrorResponse`, `ResourceNotFoundException` |
| Конфигурация | `.../config/RedisConfig.java` | Redis-кеш и сериализация |
| Миграции | `src/main/resources/db/migration/V1__create_tables.sql` | Flyway |
| Тесты | `src/test/java/...` | Модульные и интеграционные |
| Docker | `Dockerfile`, `docker-compose.yml` | Сборка и запуск app + PostgreSQL + Redis |
| Postman | `MediaportalAPI_postman_collection.json` | Коллекция запросов |
