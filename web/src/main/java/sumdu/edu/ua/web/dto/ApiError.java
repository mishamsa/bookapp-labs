package sumdu.edu.ua.web.dto;

/** Єдиний формат помилки. */
public record ApiError(int status, String error, String message, String path) {
}
