package pl.com.interview.filmcatalog.application.film.result

import pl.com.interview.filmcatalog.application.film.result.CriticScoreResult
import spock.lang.Specification

class CriticScoreResultTest extends Specification {
    
    def "should create critic score result"() {
        given: "critic score data"
        def filmId = UUID.randomUUID()
        def filmTitle = "Ida"
        def criticScore = 85
        
        when: "creating result"
        def result = new CriticScoreResult(filmId, filmTitle, criticScore)
        
        then: "result has correct values"
        result.filmId() == filmId
        result.filmTitle() == filmTitle
        result.criticScore() == criticScore
    }
}
