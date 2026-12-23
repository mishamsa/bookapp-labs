package sumdu.edu.ua.core.domain;

import java.util.List;

/** Одна сторінка результатів. Нумерація сторінок починається з 0. */
public record Page<T>(List<T> items, int page, int size, long total) {

    public int totalPages() {
        return (int) ((total + size - 1) / size);
    }
}
