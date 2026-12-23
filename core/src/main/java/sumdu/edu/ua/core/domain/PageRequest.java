package sumdu.edu.ua.core.domain;

import sumdu.edu.ua.core.exception.ValidationException;

import java.util.Set;

/** Запит сторінки: номер, розмір, поле і напрямок сортування. */
public record PageRequest(int page, int size, String sortBy, boolean descending) {

    public static final int MAX_SIZE = 100;
    private static final Set<String> SORT_FIELDS = Set.of("id", "title", "author", "year");

    public PageRequest {
        if (page < 0) {
            throw new ValidationException("page must not be negative");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new ValidationException("size must be between 1 and " + MAX_SIZE);
        }
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new ValidationException("sort must be one of id, title, author, year");
        }
    }

    /** Розбирає сортування у форматі "title" або "title,desc". */
    public static PageRequest of(int page, int size, String sort) {
        String[] parts = sort.split(",", 2);
        String direction = parts.length == 2 ? parts[1] : "asc";
        if (!direction.equals("asc") && !direction.equals("desc")) {
            throw new ValidationException("sort direction must be asc or desc");
        }
        return new PageRequest(page, size, parts[0], direction.equals("desc"));
    }
}
