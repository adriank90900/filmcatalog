package pl.com.interview.filmcatalog.infrastructure.film.filestorage

import pl.com.interview.filmcatalog.infrastructure.filestorage.FileStorageException
import spock.lang.Specification

class FileStorageExceptionTest extends Specification {
    
    def "should create exception with message"() {
        given: "an error message"
        def message = "Storage error"
        
        when: "creating exception"
        def exception = new FileStorageException(message)
        
        then: "exception has correct message"
        exception.message == message
    }
    
    def "should create exception with message and cause"() {
        given: "an error message and cause"
        def message = "Storage error"
        def cause = new IOException("IO error")
        
        when: "creating exception with cause"
        def exception = new FileStorageException(message, cause)
        
        then: "exception has correct message and cause"
        exception.message == message
        exception.cause == cause
    }
}
