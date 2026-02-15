package pl.com.interview.filmcatalog.application.film.command

import spock.lang.Specification

class CalculateRankingCommandTest extends Specification {
    
    def "should create calculate ranking command"() {
        given: "a film id"
        def filmId = UUID.randomUUID()
        
        when: "creating command"
        def command = new CalculateRankingCommand(filmId)
        
        then: "command has correct film id"
        command.filmId() == filmId
    }
}
