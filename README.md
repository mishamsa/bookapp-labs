# BookApp: каталог книг

Навчальний проєкт з дисципліни «Сучасні фреймворки програмування». Лабораторна 2: трирівнева архітектура.

## Модулі

| Модуль | Пакування | Роль |
|---|---|---|
| `core` | jar | Моделі, порти, сервіси та бізнес-правила |
| `persistence` | jar | Реалізація портів через JDBC і H2 |
| `web` | war | Сервлети, HTML, JSON, обробка помилок |

`web` і `persistence` залежать від `core`. Код `web` не звертається до `persistence`: реалізацію знаходить `ServiceLoader`.

## Запуск

Потрібні JDK 21 і Maven 3.9+.

```bash
mvn install
mvn -pl web jetty:run
```

Каталог: http://localhost:8080/books. База: `jdbc:h2:file:./data/books;AUTO_SERVER=TRUE`, користувач `sa`, пароль порожній.

## Ендпоїнти

| Метод | Шлях | Опис |
|---|---|---|
| GET | `/books?q=&page=0&size=5&sort=title,desc` | Сторінка каталогу |
| GET | `/books/{id}` | Сторінка книги з відгуками |
| GET | `/api/books`, `/api/books/{id}` | Те саме у JSON |
| POST | `/comments` | Додати відгук (`bookId`, `author`, `text`) |
| POST | `/comments/delete` | Видалити відгук (`bookId`, `commentId`), лише протягом 24 годин |

Помилки 400, 404, 409 і 500 мають формат `{"status", "error", "message", "path"}`.

## Використання ШІ

Код і документацію підготовлено з використанням Claude (Anthropic).
