package pl.com.interview.filmcatalog.infrastructure.exception

import org.springframework.http.HttpStatus
import org.springframework.validation.BindingResult
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.servlet.resource.NoResourceFoundException
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.exception.FilmSizeExceededException
import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException
import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageException
import spock.lang.Specification

class GlobalExceptionHandlerTest extends Specification {
    
    GlobalExceptionHandler handler
    
    def setup() {
        handler = new GlobalExceptionHandler()
    }
    
    def "should handle FilmNotFoundException"() {
        given: "a film not found exception"
        def exception = new FilmNotFoundException("Film not found")
        
        when: "handling the exception"
        def response = handler.handleFilmNotFound(exception)
        
        then: "returns 404 status"
        response.statusCode == HttpStatus.NOT_FOUND
        
        and: "error response contains proper code and message"
        response.body.code() == "FILM_NOT_FOUND"
        response.body.message() == "Film not found"
    }
    
    def "should handle FilmSizeExceededException"() {
        given: "a film size exceeded exception"
        def exception = new FilmSizeExceededException("File too large")
        
        when: "handling the exception"
        def response = handler.handleFilmSizeExceeded(exception)
        
        then: "returns 400 status"
        response.statusCode == HttpStatus.BAD_REQUEST
        
        and: "error response contains proper code and message"
        response.body.code() == "FILM_SIZE_EXCEEDED"
        response.body.message() == "Film size must not exceed 1GB"
    }
    
    def "should handle InvalidFilmDataException"() {
        given: "an invalid film data exception"
        def exception = new InvalidFilmDataException("Invalid data")
        
        when: "handling the exception"
        def response = handler.handleInvalidFilmData(exception)
        
        then: "returns 400 status"
        response.statusCode == HttpStatus.BAD_REQUEST
        
        and: "error response contains proper code and message"
        response.body.code() == "INVALID_FILM_DATA"
        response.body.message() == "Invalid data"
    }
    
    def "should handle DigiKatIntegrationException"() {
        given: "a DigiKat integration exception"
        def exception = new DigiKatIntegrationException("Service unavailable")
        
        when: "handling the exception"
        def response = handler.handleDigiKatIntegration(exception)
        
        then: "returns 503 status"
        response.statusCode == HttpStatus.SERVICE_UNAVAILABLE
        
        and: "error response contains proper code and message"
        response.body.code() == "DIGIKAT_UNAVAILABLE"
        response.body.message() == "External categorization service temporarily unavailable"
    }
    
    def "should handle FileStorageException"() {
        given: "a file storage exception"
        def exception = new FileStorageException("Storage failed")
        
        when: "handling the exception"
        def response = handler.handleFileStorage(exception)
        
        then: "returns 500 status"
        response.statusCode == HttpStatus.INTERNAL_SERVER_ERROR
        
        and: "error response contains proper code and message"
        response.body.code() == "FILE_STORAGE_ERROR"
        response.body.message() == "File storage operation failed"
    }
    
    def "should handle MethodArgumentNotValidException"() {
        given: "a validation exception"
        def fieldError = new FieldError("object", "field", "must not be null")
        def bindingResult = Mock(BindingResult)
        bindingResult.getFieldErrors() >> [fieldError]
        def exception = new MethodArgumentNotValidException(null, bindingResult)
        
        when: "handling the exception"
        def response = handler.handleValidation(exception)
        
        then: "returns 400 status"
        response.statusCode == HttpStatus.BAD_REQUEST
        
        and: "error response contains validation error"
        response.body.code() == "VALIDATION_ERROR"
        response.body.message().contains("field")
        response.body.message().contains("must not be null")
    }
    
    def "should handle NoResourceFoundException"() {
        given: "a no resource found exception"
        def exception = new NoResourceFoundException(null, "/favicon.ico")
        
        when: "handling the exception"
        def response = handler.handleNoResourceFound(exception)
        
        then: "returns 404 status with no body"
        response.statusCode == HttpStatus.NOT_FOUND
        response.body == null
    }
    
    def "should handle generic Exception"() {
        given: "a generic exception"
        def exception = new RuntimeException("Unexpected error")
        
        when: "handling the exception"
        def response = handler.handleGeneral(exception)
        
        then: "returns 500 status"
        response.statusCode == HttpStatus.INTERNAL_SERVER_ERROR
        
        and: "error response contains generic error"
        response.body.code() == "INTERNAL_ERROR"
        response.body.message() == "An unexpected error occurred"
    }
}
