# 🏢 Room Reservation System API

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.2-6DB33F?style=for-the-badge&logo=spring)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-336791?style=for-the-badge&logo=postgresql)
![Docker](https://img.shields.io/badge/Docker-Enabled-2496ED?style=for-the-badge&logo=docker)

RESTful API сервис для бронирования переговорных комнат и конференц-залов. Проект реализует надежную бизнес-логику с разделением прав доступа, управлением сессиями и предотвращением параллельных бронирований. Идеально подходит для демонстрации навыков backend-разработки.

## ✨ Ключевые особенности

* **Конкурентная безопасность (Race Conditions):** Реализованы пессимистичные блокировки (`PESSIMISTIC_WRITE`) на уровне базы данных. Это гарантирует, что одну комнату не смогут забронировать два пользователя на одни и те же даты при одновременных запросах.
* **Продвинутая аутентификация:** Безопасность построена на JWT (Access & Refresh токены). Рефреш токены хранятся в БД, реализован механизм отзыва сессий (Logout) и ролевая модель (`ROLE_USER`, `ROLE_ADMIN`).
* **Миграции БД:** Использование **Flyway** для версионирования структуры базы данных.
* **Динамическая фильтрация и пагинация:** Поиск комнат и бронирований с использованием **JPA Specifications** и `Pageable`.
* **Глобальная обработка ошибок:** Использование `@RestControllerAdvice` для формирования стандартизированных и понятных JSON-ответов (включая `401`, `403`, `404`, `409` и ошибки валидации).

## 🛠 Стек технологий

* **Backend:** Java 21, Spring Boot 3 (Web, Data JPA, Security, Validation)
* **Database:** PostgreSQL, Flyway (Database Migrations)
* **Security:** Spring Security, JWT (jjwt)
* **Testing:** JUnit 5, Mockito
* **Infrastructure:** Docker, Docker Compose
* **Documentation:** Swagger UI / OpenAPI 3

## 🚀 Быстрый старт (Docker)

Проект полностью контейнеризован. Для локального запуска требуется только установленный Docker.

1. **Склонируйте репозиторий:**
   ```bash
   git clone https://github.com/Equarq1/Reservation-system.git
   cd Reservation-system
   ```

2. **Запустите проект одной командой:**
   ```bash
   docker-compose up --build -d
   ```
   *Контейнеры соберут Java-приложение и поднимут PostgreSQL. Flyway автоматически применит миграции базы данных.*
   При первом запуске автоматически создаётся учетная запись администратора для тестирования защищённых эндпоинтов:
   * **Email:** `admin@example.com`
   * **Password:** `admin123`
   > ⚠️ *Значения по умолчанию предназначены для локальной разработки. Перед деплоем в production обязательно переопределите `JWT_SECRET`, `APP_ADMIN_EMAIL` и `APP_ADMIN_PASSWORD` через `.env` или переменные окружения.*

3. **Остановите проект:**
   ```bash
   docker-compose down
   ```

## 📚 Документация API (Swagger)

После запуска приложения интерактивная документация доступна по адресу:
👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

## 🔌 Основные эндпоинты

### Авторизация (`/auth`)
| Метод | Эндпоинт | Описание | Доступ |
|---|---|---|---|
| `POST` | `/auth/registration` | Регистрация нового пользователя | Public |
| `POST` | `/auth/login` | Вход и получение Access/Refresh токенов | Public |
| `POST` | `/auth/refresh` | Обновление токенов по Refresh токену | Public |
| `POST` | `/auth/logout` | Выход из системы (отзыв токена) | User / Admin |

### Управление комнатами (`/rooms`)
| Метод | Эндпоинт | Описание | Доступ |
|---|---|---|---|
| `GET` | `/rooms` | Получить список комнат (с фильтрацией/пагинацией) | User / Admin |
| `POST` | `/rooms` | Добавить новую комнату | Admin |
| `PUT` | `/rooms/{id}` | Обновить данные комнаты | Admin |
| `PATCH`| `/rooms/{id}/status` | Изменить статус комнаты | Admin |
| `DELETE`| `/rooms/{id}` | Удалить комнату | Admin |

### Бронирования (`/reservation`)
*Пересечение дат проверяется по полуинтервалу `[startDate, endDate)` (бронирования на `1–3` и `3–5` числа не конфликтуют).*

| Метод | Эндпоинт | Описание | Доступ |
|---|---|---|---|
| `GET` | `/reservation` | Получить список бронирований (свои/все) | User / Admin |
| `GET` | `/reservation/{id}`| Получить бронирование по ID | Owner / Admin |
| `POST` | `/reservation` | Создать новое бронирование | User / Admin |
| `PUT` | `/reservation/{id}`| Обновить детали бронирования | Owner / Admin |
| `POST` | `/reservation/{id}/cancel` | Отменить бронирование | Owner / Admin |
| `POST` | `/reservation/{id}/approve`| Подтвердить бронирование | Admin |
| `POST` | `/reservation/availability/check` | Проверить доступность дат | User / Admin |

## 🧪 Тестирование

Проект покрыт модульными тестами с использованием Mockito (протестирована бизнес-логика сервисов бронирования и управления комнатами, обработка конфликтов дат).

Для локального запуска тестов выполните:
```bash
./mvnw test
```
