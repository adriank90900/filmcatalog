package pl.com.interview.filmcatalog.application.film.command

import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException
import spock.lang.Specification

class SendCriticScoreCommandTest extends Specification {
    
    def "should create send critic score command"() {
        given: "a film id and critic score"
        def filmId = UUID.randomUUID()
        def criticScore = 75
        
        when: "creating command"
        def command = new SendCriticScoreCommand(filmId, criticScore)
        
        then: "command has correct values"
        command.filmId() == filmId
        command.criticScore() == criticScore
    }
    
    def "should create command with critic score 0"() {
        given: "a film id and boundary critic score"
        def filmId = UUID.randomUUID()
        
        when: "creating command with score 0"
        def command = new SendCriticScoreCommand(filmId, 0)
        
        then: "command has correct values"
        command.criticScore() == 0
    }
    
    def "should create command with critic score 100"() {
        given: "a film id and boundary critic score"
        def filmId = UUID.randomUUID()
        
        when: "creating command with score 100"
        def command = new SendCriticScoreCommand(filmId, 100)
        
        then: "command has correct values"
        command.criticScore() == 100
    }
    
    def "should throw NullPointerException for null film id"() {
        when: "creating command with null film id"
        new SendCriticScoreCommand(null, 75)
        
        then: "NullPointerException is thrown"
        thrown(NullPointerException)
    }
    
    def "should throw InvalidFilmDataException for critic score below 0"() {
        when: "creating command with negative score"
        new SendCriticScoreCommand(UUID.randomUUID(), -1)
        
        then: "InvalidFilmDataException is thrown"
        thrown(InvalidFilmDataException)
    }
    
    def "should throw InvalidFilmDataException for critic score above 100"() {
        when: "creating command with score above 100"
        new SendCriticScoreCommand(UUID.randomUUID(), 101)
        
        then: "InvalidFilmDataException is thrown"
        thrown(InvalidFilmDataException)
    }
}
