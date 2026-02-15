package pl.com.interview.filmcatalog.api.film.dto.response

import spock.lang.Specification

class FilmListResponseTest extends Specification {
    
    def "should create film list response"() {
        given: "film responses"
        def films = []
        
        when: "creating list response"
        def response = new FilmListResponse(films, 0, "ranking")
        
        then: "response has correct values"
        response.films() == films
        response.totalCount() == 0
        response.sortedBy() == "ranking"
    }
}
