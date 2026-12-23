package sumdu.edu.ua.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.exception.ValidationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageRequestTest {

    @Test
    void parsesSortDirection() {
        PageRequest request = PageRequest.of(0, 5, "title,desc");
        assertEquals("title", request.sortBy());
        assertTrue(request.descending());
    }

    @ParameterizedTest
    @CsvSource({"-1, 5, id", "0, 0, id", "0, 101, id", "0, 5, price", "0, 5, 'title,up'"})
    void rejectsInvalidValues(int page, int size, String sort) {
        assertThrows(ValidationException.class, () -> PageRequest.of(page, size, sort));
    }
}
