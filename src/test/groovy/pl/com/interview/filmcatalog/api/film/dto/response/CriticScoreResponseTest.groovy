package pl.com.interview.filmcatalog.api.film.dto.response

import spock.lang.Specification

class CriticScoreResponseTest extends Specification {
    
    def "should create critic score response"() {
        given: "critic score data"
        def filmId = UUID.randomUUID()
        def filmTitle = "Ida"
        def criticScore = 85
        
        when: "creating response"
        def response = new CriticScoreResponse(filmId, filmTitle, criticScore)
        
        then: "response has correct values"
        response.filmId() == filmId
        response.filmTitle() == filmTitle
        response.criticScore() == criticScore
    }
}
