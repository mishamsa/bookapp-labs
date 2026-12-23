# BookApp: каталог книг

Навчальний проєкт з дисципліни «Сучасні фреймворки програмування». Лабораторна 3: HTTP-рівень на мікрофреймворку Javalin.

## Модулі

| Модуль | Пакування | Роль |
|---|---|---|
| `core` | jar | Моделі, порти, сервіси та бізнес-правила |
| `persistence` | jar | Реалізація портів через JDBC і H2 |
| `web` | jar | REST API на Javalin, обробка помилок |

`web` і `persistence` залежать від `core`. Код `web` не звертається до `persistence`: реалізацію знаходить `ServiceLoader`.

## Запуск

Потрібні JDK 21 і Maven 3.9+.

```bash
mvn install
mvn -pl web exec:java
```

API: http://localhost:8080/api/books. База: `jdbc:h2:file:./data/books;AUTO_SERVER=TRUE`, користувач `sa`, пароль порожній.

## Ендпоїнти

| Метод | Шлях | Опис |
|---|---|---|
| GET | `/api/books?q=&page=0&size=5&sort=title,desc` | Список книг |
| GET | `/api/books/{id}` | Одна книга |
| GET | `/api/books/{id}/comments` | Відгуки книги |
| POST | `/api/books/{id}/comments` | Додати відгук, тіло `{"author", "text"}` |
| DELETE | `/api/books/{id}/comments/{commentId}` | Видалити відгук протягом 24 годин |

Приклади запитів для REST Client: `requests.http`.

Помилки 400, 404, 409 і 500 мають формат `{"status", "error", "message", "path"}`.

## Використання ШІ

Код і документацію підготовлено з використанням Claude (Anthropic).
