# BookApp: каталог книг

Навчальний проєкт з дисципліни «Сучасні фреймворки програмування». Лабораторна 10: обробка винятків, AOP і тестування.

## Модулі

| Модуль | Пакування | Роль |
|---|---|---|
| `core` | jar | Моделі, порти, сервіси та бізнес-правила |
| `persistence` | jar | Сутності JPA, репозиторії Spring Data, міграції Flyway |
| `web` | jar | Запуск Spring Boot, конфігурація MVC, контролери, обробка помилок |

`web` і `persistence` залежать від `core`. Код `web` не звертається до `persistence`: реалізацію портів підставляє контейнер Spring.

## Запуск

Потрібні JDK 21 і Maven 3.9+.

```bash
mvn install
java -jar web/target/web-1.0.0.jar
```

Каталог: http://localhost:8080/books. База: `jdbc:h2:file:./data/library;AUTO_SERVER=TRUE`, користувач `sa`, пароль порожній. Параметри задано в `web/src/main/resources/application.yaml`.

## Дані

Схему створюють міграції Flyway з `db/migration`. Каталог `db/demo` додає тестових користувачів (`admin / admin123`, `olena / olena123`, `ivan / ivan1234`) і відгуки, він призначений лише для локального запуску.

## Права доступу

| Роль | Можливості |
|---|---|
| Гість | Лише вхід і реєстрація; API повертає 401 |
| USER | Перегляд книг і коментарів, додавання коментарів |
| ADMIN | Усе: книги, видалення коментарів, REST API |

API приймає HTTP Basic: `curl -u admin:admin123 http://localhost:8080/api/books`. Якщо задати `CONFIRM_EMAIL=true`, новий користувач має перейти за посиланням із листа.

## Листи

Після додавання книги через форму застосунок надсилає HTML-лист. Параметри задаються змінними середовища:

```bash
export MAIL_USERNAME=ваш_логін@gmail.com
export MAIL_PASSWORD=16_символів_App_Password
export MAIL_TO=отримувач@gmail.com
java -jar web/target/web-1.0.0.jar
```

App Password створюється в Google Account > Security > App Passwords за увімкненої двофакторної автентифікації. Для перевірки без Gmail підійде Mailpit: `docker run -p 1025:1025 -p 8025:8025 axllent/mailpit`, далі `MAIL_HOST=localhost MAIL_PORT=1025 MAIL_AUTH=false MAIL_STARTTLS=false`.

## Ендпоїнти

Сторінки (Thymeleaf, мова за заголовком `Accept-Language`: українська або англійська):

| Метод | Шлях | Опис |
|---|---|---|
| GET | `/books?q=&page=0&size=5&sort=title,desc` | Список книг |
| GET | `/books/{id}` | Сторінка книги з відгуками |
| GET, POST | `/books/add` | Форма додавання книги |
| GET | `/users/{id}/comments` | Коментарі користувача |
| GET, POST | `/books/{id}/edit` | Редагування книги |
| GET, POST | `/login`, `/register` | Вхід і реєстрація |
| GET | `/confirm?code=` | Підтвердження адреси |
| POST | `/comments`, `/comments/delete` | Додати або видалити відгук |

REST API:

| Метод | Шлях | Опис |
|---|---|---|
| GET, POST | `/api/books` | Список книг, додавання книги |
| GET, PUT, DELETE | `/api/books/{id}` | Одна книга |
| POST | `/api/comments` | Додати відгук |
| DELETE | `/api/books/{bookId}/comments/{commentId}` | Видалити відгук протягом 24 годин |

Помилки мають формат `{"error": "..."}`. Для видалення коментаря потрібен параметр `createdAt`.

## Тести

`mvn verify` запускає юніт-тести `core`, тести репозиторіїв, правила ArchUnit, тести сторінок, API та прав доступу, а також інтеграційний тест `CommentDeleteExceptionIT`.

## Використання ШІ

Код і документацію підготовлено з використанням Claude (Anthropic).
