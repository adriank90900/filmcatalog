package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class GetFilmDetailsCommandTest extends Specification {
    
    def "should create get film details command"() {
        given: "a film id"
        def filmId = UUID.randomUUID()
        
        when: "creating command"
        def command = new GetFilmDetailsCommand(filmId)
        
        then: "command has correct film id"
        command.filmId() == filmId
    }
}
