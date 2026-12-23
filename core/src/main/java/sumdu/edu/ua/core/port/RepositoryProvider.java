package sumdu.edu.ua.core.port;

/**
 * Точка підключення шару даних. Web знаходить реалізацію через ServiceLoader
 * і тому не залежить від модуля persistence.
 */
public interface RepositoryProvider {

    CatalogRepositoryPort catalog();

    CommentRepositoryPort comments();
}
