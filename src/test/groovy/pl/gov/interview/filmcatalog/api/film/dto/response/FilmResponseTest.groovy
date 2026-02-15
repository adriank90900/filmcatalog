package pl.com.interview.filmcatalog.api.film.dto.response

import spock.lang.Specification

import java.time.Instant

class FilmResponseTest extends Specification {
    
    def "should create film response"() {
        given: "film data"
        def id = UUID.randomUUID()
        def createdDate = Instant.now()
        def modifiedDate = Instant.now()
        
        when: "creating response"
        def response = new FilmResponse(
            id,
            "Test Film",
            "Test Director",
            2024,
            1024L * 1024L,
            1L,
            85,
            "/path/to/file",
            "POLISH_PISF",
            Set.of("NETFLIX"),
            "GOOD",
            createdDate,
            modifiedDate
        )
        
        then: "response has correct values"
        response.id() == id
        response.title() == "Test Film"
        response.director() == "Test Director"
        response.productionYear() == 2024
        response.fileSizeBytes() == 1024L * 1024L
        response.fileSizeMB() == 1L
        response.ranking() == 85
        response.filePath() == "/path/to/file"
        response.productionType() == "POLISH_PISF"
        response.streamingPlatforms().contains("NETFLIX")
        response.userRating() == "GOOD"
        response.createdDate() == createdDate
        response.modifiedDate() == modifiedDate
    }
}
