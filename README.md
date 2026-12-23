# BookApp: каталог книг

Навчальний проєкт з дисципліни «Сучасні фреймворки програмування». Лабораторна 5: Spring MVC.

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

API: http://localhost:8080/books. База: `jdbc:h2:file:./data/books;AUTO_SERVER=TRUE`, користувач `sa`, пароль порожній. Параметри задано в `web/src/main/resources/application.yaml`.

## Ендпоїнти

| Метод | Шлях | Опис |
|---|---|---|
| GET | `/books?q=&page=0&size=5&sort=title,desc` | Список книг |
| GET | `/books/{id}` | Книга з відгуками |
| POST | `/books` | Додати книгу, тіло `{"title", "author", "year"}` |
| PUT | `/books/{id}` | Оновити книгу |
| DELETE | `/books/{id}` | Видалити книгу разом із відгуками |
| POST | `/comments` | Додати відгук, тіло `{"bookId", "author", "text"}` |
| DELETE | `/books/{bookId}/comments/{commentId}` | Видалити відгук протягом 24 годин |

Помилки 400, 404, 409 і 500 мають формат `{"status", "error", "message", "path"}`.

## Використання ШІ

Код і документацію підготовлено з використанням Claude (Anthropic).
