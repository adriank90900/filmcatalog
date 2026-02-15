package pl.com.interview.filmcatalog.infrastructure.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import pl.com.interview.filmcatalog.api.film.dto.response.ErrorResponse;
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.exception.FilmSizeExceededException;
import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException;
import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageException;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(FilmNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmNotFound(FilmNotFoundException ex) {
        log.warn("Film not found: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("FILM_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(FilmSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFilmSizeExceeded(FilmSizeExceededException ex) {
        log.error("Film size exceeded: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("FILM_SIZE_EXCEEDED", 
                  "Film size must not exceed 1GB"));
    }

    @ExceptionHandler(InvalidFilmDataException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFilmData(InvalidFilmDataException ex) {
        log.error("Invalid film data: {}", ex.getMessage());
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("INVALID_FILM_DATA", ex.getMessage()));
    }

    @ExceptionHandler(DigiKatIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleDigiKatIntegration(DigiKatIntegrationException ex) {
        log.error("DigiKat integration error: {}", ex.getMessage(), ex);
        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(new ErrorResponse("DIGIKAT_UNAVAILABLE", 
                  "External categorization service temporarily unavailable"));
    }

    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ErrorResponse> handleFileStorage(FileStorageException ex) {
        log.error("File storage error: {}", ex.getMessage(), ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("FILE_STORAGE_ERROR", 
                  "File storage operation failed"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));
        
        log.warn("Validation error: {}", message);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("VALIDATION_ERROR", message));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Void> handleNoResourceFound(NoResourceFoundException ex) {
        // Silently ignore missing static resources like favicon.ico
        // These are typically browser requests that don't require error logging
        log.debug("Static resource not found: {}", ex.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("INTERNAL_ERROR",
                  "An unexpected error occurred"));
    }
}
