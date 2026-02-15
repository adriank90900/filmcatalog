package pl.com.interview.filmcatalog.domain.film.exception;


public class InvalidFilmDataException extends DomainException {
    
    public InvalidFilmDataException(String message) {
        super(message);
    }
}
