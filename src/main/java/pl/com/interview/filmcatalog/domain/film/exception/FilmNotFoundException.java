package pl.com.interview.filmcatalog.domain.film.exception;

import java.util.UUID;


public class FilmNotFoundException extends DomainException {
    
    public FilmNotFoundException(UUID filmId) {
        super("Film not found: " + filmId);
    }
    
    public FilmNotFoundException(String message) {
        super(message);
    }
}
