package pl.com.interview.filmcatalog.domain.film.exception

import spock.lang.Specification

class FilmSizeExceededExceptionTest extends Specification {
    
    def "should create exception with message"() {
        given: "an error message"
        def message = "Film size exceeded limit"
        
        when: "creating exception"
        def exception = new FilmSizeExceededException(message)
        
        then: "exception has correct message"
        exception.message == message
    }
}
