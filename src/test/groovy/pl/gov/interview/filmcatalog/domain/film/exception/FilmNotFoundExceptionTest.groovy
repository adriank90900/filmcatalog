package pl.com.interview.filmcatalog.domain.film.exception

import spock.lang.Specification

class FilmNotFoundExceptionTest extends Specification {
    
    def "should create exception with film id"() {
        given: "a film id"
        def filmId = UUID.randomUUID()
        
        when: "creating exception"
        def exception = new FilmNotFoundException(filmId)
        
        then: "exception has correct message"
        exception.message.contains(filmId.toString())
    }
}
