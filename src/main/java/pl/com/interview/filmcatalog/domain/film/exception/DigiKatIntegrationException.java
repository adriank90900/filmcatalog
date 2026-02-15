package pl.com.interview.filmcatalog.domain.film.exception;


public class DigiKatIntegrationException extends DomainException {
    
    public DigiKatIntegrationException(String message) {
        super(message);
    }
    
    public DigiKatIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
