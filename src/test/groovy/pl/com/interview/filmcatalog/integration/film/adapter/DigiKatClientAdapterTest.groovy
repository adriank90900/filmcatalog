package pl.com.interview.filmcatalog.integration.film.adapter

import java.time.Instant
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import pl.com.interview.filmcatalog.integration.digikat.adapter.DigiKatClientAdapter
import pl.com.interview.filmcatalog.integration.digikat.client.DigiKatRestClient
import spock.lang.Specification

class DigiKatClientAdapterTest extends Specification {
    
    DigiKatRestClient restClient
    DigiKatClientAdapter adapter
    
    def setup() {
        restClient = Mock()
        adapter = new DigiKatClientAdapter(restClient)
    }
    
    def "should fetch film data successfully"() {
        given: "a film title"
        def title = "Test Film"
        def filmData = new DigiKatFilmData(
            title,
            ProductionType.POLISH_PISF,
            Set.of(StreamingPlatform.NETFLIX),
            UserRating.GOOD,
            Instant.now()
        )
        restClient.fetchFilmData(title) >> filmData
        
        when: "fetching film data"
        def result = adapter.fetchFilmData(title)
        
        then: "film data is returned"
        result != null
        result.title() == title
        result.productionType() == ProductionType.POLISH_PISF
    }
    
    def "should throw DigiKatIntegrationException on failure"() {
        given: "a film title"
        def title = "Test Film"
        restClient.fetchFilmData(title) >> { throw new RuntimeException("Connection error") }
        
        when: "fetching film data"
        adapter.fetchFilmData(title)
        
        then: "exception is thrown"
        def ex = thrown(DigiKatIntegrationException)
        ex.message.contains(title)
    }
    
    def "should send critic score successfully"() {
        given: "a film title and critic score"
        def title = "Test Film"
        def score = 85
        
        when: "sending critic score"
        adapter.sendCriticScore(title, score)
        
        then: "rest client is called"
        1 * restClient.sendCriticScore(title, score)
    }
    
    def "should throw DigiKatIntegrationException on sendCriticScore failure"() {
        given: "a film title and critic score"
        def title = "Test Film"
        def score = 85
        restClient.sendCriticScore(title, score) >> { throw new RuntimeException("Connection error") }
        
        when: "sending critic score"
        adapter.sendCriticScore(title, score)
        
        then: "exception is thrown"
        def ex = thrown(DigiKatIntegrationException)
        ex.message.contains(title)
    }
}
