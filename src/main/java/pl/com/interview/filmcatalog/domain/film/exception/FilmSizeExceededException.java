package pl.com.interview.filmcatalog.domain.film.exception;


public class FilmSizeExceededException extends DomainException {
    
    public FilmSizeExceededException(String message) {
        super(message);
    }
}
