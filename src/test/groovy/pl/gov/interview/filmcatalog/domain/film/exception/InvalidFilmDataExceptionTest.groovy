package pl.com.interview.filmcatalog.domain.film.exception

import spock.lang.Specification

class InvalidFilmDataExceptionTest extends Specification {
    
    def "should create exception with message"() {
        given: "an error message"
        def message = "Invalid film data"
        
        when: "creating exception"
        def exception = new InvalidFilmDataException(message)
        
        then: "exception has correct message"
        exception.message == message
    }
}
