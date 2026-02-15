package pl.com.interview.filmcatalog.domain.film.exception

import spock.lang.Specification

class DigiKatIntegrationExceptionTest extends Specification {
    
    def "should create exception with message"() {
        given: "an error message"
        def message = "DigiKat integration failed"
        
        when: "creating exception"
        def exception = new DigiKatIntegrationException(message)
        
        then: "exception has correct message"
        exception.message == message
    }
    
    def "should create exception with message and cause"() {
        given: "an error message and cause"
        def message = "DigiKat integration failed"
        def cause = new RuntimeException("Connection error")
        
        when: "creating exception with cause"
        def exception = new DigiKatIntegrationException(message, cause)
        
        then: "exception has correct message and cause"
        exception.message == message
        exception.cause == cause
    }
}
