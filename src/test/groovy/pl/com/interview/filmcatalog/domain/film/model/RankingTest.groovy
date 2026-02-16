package pl.com.interview.filmcatalog.domain.film.model

import pl.com.interview.filmcatalog.domain.film.model.Ranking
import spock.lang.Specification

class RankingTest extends Specification {
    
    def "should create ranking with value"() {
        given: "a ranking value"
        def value = 85
        
        when: "creating ranking"
        def ranking = Ranking.of(value)
        
        then: "ranking has correct value"
        ranking.value == value
    }
    
    def "should create ranking from static factory"() {
        given: "a ranking value"
        def value = 90
        
        when: "creating ranking"
        def ranking = Ranking.of(value)
        
        then: "ranking has correct value"
        ranking.value == value
    }
    
    def "should create initial ranking with zero value"() {
        when: "creating initial ranking"
        def ranking = Ranking.initial()
        
        then: "ranking has zero value"
        ranking.value == 0
    }
    
    def "should throw exception when creating ranking with null value"() {
        when: "creating ranking with null value"
        Ranking.of(null)
        
        then: "exception is thrown"
        def exception = thrown(IllegalArgumentException)
        exception.message == "Ranking cannot be null or negative"
    }
    
    def "should throw exception when creating ranking with negative value"() {
        when: "creating ranking with negative value"
        Ranking.of(-1)
        
        then: "exception is thrown"
        def exception = thrown(IllegalArgumentException)
        exception.message == "Ranking cannot be null or negative"
    }
}
