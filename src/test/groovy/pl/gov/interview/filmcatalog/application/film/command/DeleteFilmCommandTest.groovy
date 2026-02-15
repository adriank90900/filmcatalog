package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class DeleteFilmCommandTest extends Specification {
    
    def "should create delete film command"() {
        given: "a film id"
        def filmId = UUID.randomUUID()
        
        when: "creating command"
        def command = new DeleteFilmCommand(filmId)
        
        then: "command has correct film id"
        command.filmId() == filmId
    }
}
