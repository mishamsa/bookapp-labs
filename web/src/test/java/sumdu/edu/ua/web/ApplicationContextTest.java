package sumdu.edu.ua.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.config.AppProperties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.datasource.url=jdbc:h2:mem:context", "app.default-page-size=3"})
class ApplicationContextTest {

    @Autowired
    private CatalogService catalog;
    @Autowired
    private CommentService comments;
    @Autowired
    private CatalogRepositoryPort repository;
    @Autowired
    private AppProperties properties;
    @Autowired
    private TestRestTemplate http;

    @Test
    void wiresBeansFromAllModules() {
        assertNotNull(comments);
        assertTrue(repository.getClass().getPackageName().startsWith("sumdu.edu.ua.persistence"));
        assertEquals(7, catalog.search("", PageRequest.of(0, 1, "id")).total());
    }

    @Test
    void readsCustomPropertiesAndUsesThemInControllers() {
        assertEquals(3, properties.defaultPageSize());
        var response = http.withBasicAuth("admin", "admin123").getForEntity("/api/books", String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().contains("\"size\":3"));
    }
}
