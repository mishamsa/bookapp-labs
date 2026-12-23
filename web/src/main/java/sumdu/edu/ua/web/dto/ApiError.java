package sumdu.edu.ua.web.dto;

/** Єдиний формат помилки: {"error": "..."}. Код стану передається самою відповіддю. */
public record ApiError(String error) {
}
