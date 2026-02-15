package pl.com.interview.filmcatalog.domain.film.exception

import spock.lang.Specification

class DomainExceptionTest extends Specification {
    
    def "should create exception with message"() {
        given: "an error message"
        def message = "Domain error occurred"
        
        when: "creating exception"
        def exception = new DomainException(message)
        
        then: "exception has correct message"
        exception.message == message
    }
    
    def "should create exception with message and cause"() {
        given: "an error message and cause"
        def message = "Domain error occurred"
        def cause = new RuntimeException("Root cause")
        
        when: "creating exception with cause"
        def exception = new DomainException(message, cause)
        
        then: "exception has correct message and cause"
        exception.message == message
        exception.cause == cause
    }
}
