package pl.com.interview.filmcatalog.infrastructure.exception;

import java.util.UUID;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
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
import pl.com.interview.filmcatalog.infrastructure.filter.RequestLoggingFilter;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(FilmNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmNotFound(FilmNotFoundException ex) {
        String traceId = getTraceId();
        log.warn("Film not found: {} [traceId={}]", ex.getMessage(), traceId);
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("FILM_NOT_FOUND", ex.getMessage(), traceId));
    }

    @ExceptionHandler(FilmSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleFilmSizeExceeded(FilmSizeExceededException ex) {
        String traceId = getTraceId();
        log.error("Film size exceeded: {} [traceId={}]", ex.getMessage(), traceId);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("FILM_SIZE_EXCEEDED",
                  "Film size must not exceed 1GB", traceId));
    }

    @ExceptionHandler(InvalidFilmDataException.class)
    public ResponseEntity<ErrorResponse> handleInvalidFilmData(InvalidFilmDataException ex) {
        String traceId = getTraceId();
        log.error("Invalid film data: {} [traceId={}]", ex.getMessage(), traceId);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("INVALID_FILM_DATA", ex.getMessage(), traceId));
    }

    @ExceptionHandler(DigiKatIntegrationException.class)
    public ResponseEntity<ErrorResponse> handleDigiKatIntegration(DigiKatIntegrationException ex) {
        String traceId = getTraceId();
        log.error("DigiKat integration error: {} [traceId={}]", ex.getMessage(), traceId, ex);
        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(new ErrorResponse("DIGIKAT_UNAVAILABLE",
                  "External categorization service temporarily unavailable", traceId));
    }

    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ErrorResponse> handleFileStorage(FileStorageException ex) {
        String traceId = getTraceId();
        log.error("File storage error: {} [traceId={}]", ex.getMessage(), traceId, ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("FILE_STORAGE_ERROR",
                  "File storage operation failed", traceId));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String traceId = getTraceId();
        String message = ex.getBindingResult().getFieldErrors().stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.joining(", "));

        log.warn("Validation error: {} [traceId={}]", message, traceId);
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("VALIDATION_ERROR", message, traceId));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Void> handleNoResourceFound(NoResourceFoundException ex) {
        log.debug("Static resource not found: {}", ex.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        String traceId = getTraceId();
        log.error("Unexpected error [traceId={}]", traceId, ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("INTERNAL_ERROR",
                  "An unexpected error occurred", traceId));
    }

    private String getTraceId() {
        String traceId = MDC.get(RequestLoggingFilter.TRACE_ID_MDC_KEY);
        return traceId != null ? traceId : UUID.randomUUID().toString();
    }
}
