package pl.com.interview.filmcatalog.integration.film.adapter

import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import pl.com.interview.filmcatalog.integration.digikat.adapter.DigiKatMockAdapter
import spock.lang.Specification

class DigiKatMockAdapterTest extends Specification {
    
    DigiKatMockAdapter adapter
    
    def setup() {
        adapter = new DigiKatMockAdapter()
    }
    
    def "should fetch film data for Polish film"() {
        given: "a Polish film title"
        def title = "Ida"
        
        when: "fetching film data"
        def result = adapter.fetchFilmData(title)
        
        then: "returns Polish production type"
        result != null
        result.title() == title
        result.productionType() in [ProductionType.POLISH_PISF, ProductionType.POLISH_OTHER]
        result.userRating() != null
        result.streamingPlatforms() != null
    }
    
    def "should fetch film data for foreign film"() {
        given: "a foreign film title"
        def title = "Foreign Film"
        
        when: "fetching film data"
        def result = adapter.fetchFilmData(title)
        
        then: "returns foreign production type"
        result != null
        result.title() == title
        result.productionType() == ProductionType.FOREIGN
    }
    
    def "should determine rating based on title length"() {
        when: "fetching data for short title"
        def shortResult = adapter.fetchFilmData("Short")
        
        then: "rating is POOR"
        shortResult.userRating() == UserRating.POOR
        
        when: "fetching data for medium title"
        def mediumResult = adapter.fetchFilmData("Medium Length Title")
        
        then: "rating is GOOD"
        mediumResult.userRating() == UserRating.GOOD
        
        when: "fetching data for long title"
        def longResult = adapter.fetchFilmData("Very Long Title That Exceeds Twenty Five Characters")
        
        then: "rating is OUTSTANDING"
        longResult.userRating() == UserRating.OUTSTANDING
    }
    
    def "should throw exception for null title"() {
        when: "fetching data with null title"
        adapter.fetchFilmData(null)
        
        then: "exception is thrown"
        thrown(NullPointerException)
    }
    
    def "should determine platforms based on title hash"() {
        given: "a film title"
        def title = "Test Film"
        
        when: "fetching film data"
        def result = adapter.fetchFilmData(title)
        
        then: "platforms are determined"
        result.streamingPlatforms() != null
    }
    
    def "should send critic score without throwing"() {
        given: "a film title and critic score"
        def title = "Ida"
        def score = 85
        
        when: "sending critic score"
        adapter.sendCriticScore(title, score)
        
        then: "no exception is thrown"
        noExceptionThrown()
    }
}
