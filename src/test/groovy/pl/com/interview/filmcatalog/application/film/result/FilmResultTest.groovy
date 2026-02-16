package pl.com.interview.filmcatalog.application.film.result

import java.time.Instant
import pl.com.interview.filmcatalog.application.film.result.FilmResult
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import spock.lang.Specification

class FilmResultTest extends Specification {
    
    def "should create film result"() {
        given: "film data"
        def id = UUID.randomUUID()
        def now = Instant.now()
        
        when: "creating result"
        def result = new FilmResult(
            id,
            "Test Film",
            "Test Director",
            2024,
            1024L,
            85,
            "/path/to/file",
            ProductionType.POLISH_PISF,
            Set.of(StreamingPlatform.NETFLIX),
            UserRating.GOOD,
            now,
            now
        )
        
        then: "result has correct values"
        result.id() == id
        result.title() == "Test Film"
        result.director() == "Test Director"
        result.productionYear() == 2024
        result.fileSizeBytes() == 1024L
        result.ranking() == 85
        result.filePath() == "/path/to/file"
        result.productionType() == ProductionType.POLISH_PISF
        result.streamingPlatforms().contains(StreamingPlatform.NETFLIX)
        result.userRating() == UserRating.GOOD
        result.createdDate() == now
        result.modifiedDate() == now
    }
}
