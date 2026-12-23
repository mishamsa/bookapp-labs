# BookApp: каталог книг

Навчальний проєкт з дисципліни «Сучасні фреймворки програмування». Лабораторна 7: HTML-листи на FreeMarker.

## Модулі

| Модуль | Пакування | Роль |
|---|---|---|
| `core` | jar | Моделі, порти, сервіси та бізнес-правила |
| `persistence` | jar | Реалізація портів через JDBC і H2 |
| `web` | jar | Запуск Spring Boot, конфігурація MVC, контролери, обробка помилок |

`web` і `persistence` залежать від `core`. Код `web` не звертається до `persistence`: реалізацію портів підставляє контейнер Spring.

## Запуск

Потрібні JDK 21 і Maven 3.9+.

```bash
mvn install
java -jar web/target/web-1.0.0.jar
```

Каталог: http://localhost:8080/books. База: `jdbc:h2:file:./data/books;AUTO_SERVER=TRUE`, користувач `sa`, пароль порожній. Параметри задано в `web/src/main/resources/application.yaml`.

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
| POST | `/comments`, `/comments/delete` | Додати або видалити відгук |

REST API:

| Метод | Шлях | Опис |
|---|---|---|
| GET, POST | `/api/books` | Список книг, додавання книги |
| GET, PUT, DELETE | `/api/books/{id}` | Одна книга |
| POST | `/api/comments` | Додати відгук |
| DELETE | `/api/books/{bookId}/comments/{commentId}` | Видалити відгук протягом 24 годин |

Помилки API мають формат `{"status", "error", "message", "path"}`.

## Використання ШІ

Код і документацію підготовлено з використанням Claude (Anthropic).
