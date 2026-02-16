package pl.com.interview.filmcatalog.application.film.result

import pl.com.interview.filmcatalog.application.film.result.RankingResult
import spock.lang.Specification

class RankingResultTest extends Specification {
    
    def "should create ranking result"() {
        given: "ranking data"
        def filmId = UUID.randomUUID()
        def ranking = 85
        
        when: "creating result"
        def result = new RankingResult(filmId, ranking)
        
        then: "result has correct values"
        result.filmId() == filmId
        result.ranking() == ranking
    }
}
