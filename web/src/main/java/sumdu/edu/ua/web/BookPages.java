package sumdu.edu.ua.web;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Формує HTML. Усі дані користувача проходять через esc(). */
final class BookPages {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());

    private BookPages() {
    }

    static String list(String root, String query, PageRequest request, Page<Book> page) {
        StringBuilder rows = new StringBuilder();
        for (Book b : page.items()) {
            rows.append("<tr><td><a href=\"%s/books/%d\">%s</a></td><td>%s</td><td>%d</td></tr>\n"
                    .formatted(root, b.getId(), esc(b.getTitle()), esc(b.getAuthor()), b.getYear()));
        }
        if (page.items().isEmpty()) {
            rows.append("<tr><td colspan=\"3\">Нічого не знайдено</td></tr>");
        }
        String sort = request.sortBy() + (request.descending() ? ",desc" : "");
        StringBuilder pager = new StringBuilder();
        for (int i = 0; i < page.totalPages(); i++) {
            pager.append(i == page.page()
                    ? "<strong>%d</strong> ".formatted(i + 1)
                    : "<a href=\"%s\">%d</a> ".formatted(link(root, query, i, page.size(), sort), i + 1));
        }
        return layout("Каталог книг", """
                <h1>Каталог книг</h1>
                <form action="%s/books">
                  <input name="q" value="%s" aria-label="Пошук" placeholder="Назва або автор">
                  <button>Знайти</button>
                </form>
                <table>
                <tr><th>%s</th><th>%s</th><th>%s</th></tr>
                %s</table>
                <p>Усього: %d. Сторінки: %s</p>
                """.formatted(root, esc(query),
                sortLink(root, query, request, "title", "Назва"),
                sortLink(root, query, request, "author", "Автор"),
                sortLink(root, query, request, "year", "Рік"),
                rows, page.total(), pager));
    }

    static String details(String root, Book book, List<Comment> comments) {
        StringBuilder items = new StringBuilder();
        for (Comment c : comments) {
            items.append("""
                    <li><strong>%s</strong> <time>%s</time>
                    <p>%s</p>
                    <form method="post" action="%s/comments/delete">
                      <input type="hidden" name="bookId" value="%d">
                      <input type="hidden" name="commentId" value="%d">
                      <button>Видалити</button>
                    </form></li>
                    """.formatted(esc(c.getAuthor()), DATE.format(c.getCreatedAt()), esc(c.getText()),
                    root, book.getId(), c.getId()));
        }
        return layout(book.getTitle(), """
                <p><a href="%s/books">До каталогу</a></p>
                <h1>%s</h1>
                <p>%s, %d</p>
                <h2>Відгуки (%d)</h2>
                <ul>%s</ul>
                <h2>Новий відгук</h2>
                <form method="post" action="%s/comments">
                  <input type="hidden" name="bookId" value="%d">
                  <label>Автор <input name="author" maxlength="64" required></label>
                  <label>Текст <textarea name="text" rows="3" maxlength="1000" required></textarea></label>
                  <button>Додати</button>
                </form>
                """.formatted(root, esc(book.getTitle()), esc(book.getAuthor()), book.getYear(),
                comments.size(), items, root, book.getId()));
    }

    private static String sortLink(String root, String query, PageRequest request, String field, String label) {
        boolean ascendingNow = request.sortBy().equals(field) && !request.descending();
        return "<a href=\"%s\">%s</a>".formatted(
                link(root, query, 0, request.size(), field + (ascendingNow ? ",desc" : "")), label);
    }

    private static String link(String root, String query, int page, int size, String sort) {
        return "%s/books?q=%s&amp;page=%d&amp;size=%d&amp;sort=%s".formatted(
                root, URLEncoder.encode(query, StandardCharsets.UTF_8), page, size, sort);
    }

    private static String layout(String title, String body) {
        return """
                <!DOCTYPE html>
                <html lang="uk">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>%s</title>
                <style>
                body { font-family: system-ui, sans-serif; max-width: 760px; margin: 2rem auto; padding: 0 1rem; color: #222; }
                table { width: 100%%; border-collapse: collapse; margin-top: 1rem; }
                th, td { text-align: left; padding: .5rem; border-bottom: 1px solid #ddd; }
                input, textarea, button { font: inherit; padding: .4rem; }
                label { display: block; margin-bottom: .75rem; }
                label input, textarea { display: block; width: 100%%; box-sizing: border-box; }
                ul { padding: 0; }
                li { list-style: none; border-top: 1px solid #ddd; padding: .75rem 0; }
                li p { margin: .35rem 0; white-space: pre-wrap; overflow-wrap: anywhere; }
                time { color: #666; font-size: .85rem; }
                </style>
                </head>
                <body>
                %s</body>
                </html>
                """.formatted(esc(title), body);
    }

    static String esc(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
