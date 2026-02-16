package pl.com.interview.filmcatalog.api.film.dto.response

import spock.lang.Specification

class RankingResponseTest extends Specification {
    
    def "should create ranking response"() {
        given: "ranking data"
        def filmId = UUID.randomUUID()
        def ranking = 85
        def message = "Ranking calculated"
        
        when: "creating response"
        def response = new RankingResponse(filmId, ranking, message)
        
        then: "response has correct values"
        response.filmId() == filmId
        response.ranking() == ranking
        response.message() == message
    }
}
