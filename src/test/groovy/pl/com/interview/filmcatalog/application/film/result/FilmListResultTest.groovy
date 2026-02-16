package pl.com.interview.filmcatalog.application.film.result

import pl.com.interview.filmcatalog.application.film.result.FilmListResult
import spock.lang.Specification

class FilmListResultTest extends Specification {
    
    def "should create film list result"() {
        given: "film results"
        def films = []
        
        when: "creating list result"
        def result = new FilmListResult(films, 0, "ranking")
        
        then: "result has correct values"
        result.films() == films
        result.totalCount() == 0
        result.sortedBy() == "ranking"
    }
}
