package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class DownloadFilmCommandTest extends Specification {
    
    def "should create download film command"() {
        given: "a film id"
        def filmId = UUID.randomUUID()
        
        when: "creating command"
        def command = new DownloadFilmCommand(filmId)
        
        then: "command has correct film id"
        command.filmId() == filmId
    }
}
