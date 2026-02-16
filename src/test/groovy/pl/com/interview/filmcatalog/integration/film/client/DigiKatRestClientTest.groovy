package pl.com.interview.filmcatalog.integration.film.client

import java.time.Instant
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import pl.com.interview.filmcatalog.integration.digikat.client.DigiKatRestClient
import pl.com.interview.filmcatalog.integration.digikat.config.DigiKatConfig
import pl.com.interview.filmcatalog.integration.digikat.dto.DigiKatResponse
import spock.lang.Specification

class DigiKatRestClientTest extends Specification {

    DigiKatConfig config
    DigiKatRestClient client

    def setup() {
        config = Mock(DigiKatConfig)
        config.getBaseUrl() >> "http://localhost:8080"
        config.getTimeout() >> 5000
        client = new DigiKatRestClient(config)
    }

    def "should create rest client with base url"() {
        given: "a new config mock"
        def newConfig = Mock(DigiKatConfig)

        when: "client is initialized"
        def testClient = new DigiKatRestClient(newConfig)

        then: "client is created"
        testClient != null
        1 * newConfig.getBaseUrl() >> "http://localhost:8080"
        2 * newConfig.getTimeout() >> 5000
    }

    def "should map production type POLISH_PISF correctly"() {
        given: "a DigiKat response with PISF production"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            "WYBITNY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "production type is POLISH_PISF"
        result.productionType() == ProductionType.POLISH_PISF
    }

    def "should map production type POLISH_OTHER correctly"() {
        given: "a DigiKat response with other Polish production"
        def response = new DigiKatResponse(
            "Test Film",
            1,
            Set.of("NETFLIX"),
            "DOBRY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "production type is POLISH_OTHER"
        result.productionType() == ProductionType.POLISH_OTHER
    }

    def "should map production type FOREIGN correctly"() {
        given: "a DigiKat response with foreign production"
        def response = new DigiKatResponse(
            "Test Film",
            2,
            Set.of("NETFLIX"),
            "WYBITNY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "production type is FOREIGN"
        result.productionType() == ProductionType.FOREIGN
    }

    def "should map null production type to FOREIGN"() {
        given: "a DigiKat response with null production"
        def response = new DigiKatResponse(
            "Test Film",
            null,
            Set.of("NETFLIX"),
            "WYBITNY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "production type is FOREIGN"
        result.productionType() == ProductionType.FOREIGN
    }

    def "should map streaming platforms correctly"() {
        given: "a DigiKat response with streaming platforms"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX", "HBO", "DISNEY"),
            "WYBITNY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "streaming platforms are mapped"
        result.streamingPlatforms().size() == 3
        result.streamingPlatforms().contains(StreamingPlatform.NETFLIX)
        result.streamingPlatforms().contains(StreamingPlatform.HBO)
        result.streamingPlatforms().contains(StreamingPlatform.DISNEY)
    }

    def "should handle null streaming platforms"() {
        given: "a DigiKat response with null platforms"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            null,
            "WYBITNY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "empty set is returned"
        result.streamingPlatforms().isEmpty()
    }

    def "should handle unknown streaming platforms"() {
        given: "a DigiKat response with unknown platform"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX", "UNKNOWN_PLATFORM"),
            "WYBITNY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "only known platforms are mapped"
        result.streamingPlatforms().size() == 1
        result.streamingPlatforms().contains(StreamingPlatform.NETFLIX)
    }

    def "should map user rating OUTSTANDING correctly"() {
        given: "a DigiKat response with WYBITNY rating"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            "WYBITNY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "user rating is OUTSTANDING"
        result.userRating() == UserRating.OUTSTANDING
    }

    def "should map user rating GOOD correctly"() {
        given: "a DigiKat response with DOBRY rating"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            "DOBRY",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "user rating is GOOD"
        result.userRating() == UserRating.GOOD
    }

    def "should map unknown user rating to POOR"() {
        given: "a DigiKat response with unknown rating"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            "UNKNOWN",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "user rating is POOR"
        result.userRating() == UserRating.POOR
    }

    def "should map null user rating to POOR"() {
        given: "a DigiKat response with null rating"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            null,
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "user rating is POOR"
        result.userRating() == UserRating.POOR
    }

    def "should handle null last update timestamp"() {
        given: "a DigiKat response with null timestamp"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            "WYBITNY",
            null
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "current timestamp is used"
        result.lastUpdate() != null
        result.lastUpdate().isBefore(Instant.now().plusSeconds(1))
    }

    def "should parse ISO timestamp correctly"() {
        given: "a DigiKat response with ISO timestamp"
        def timestamp = "2024-01-15T10:30:00Z"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            "WYBITNY",
            timestamp
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "timestamp is parsed correctly"
        result.lastUpdate() == Instant.parse(timestamp)
    }

    def "should map complete DigiKat response correctly"() {
        given: "a complete DigiKat response"
        def timestamp = "2024-01-15T10:30:00Z"
        def response = new DigiKatResponse(
            "Ida",
            0,
            Set.of("NETFLIX", "HBO"),
            "WYBITNY",
            timestamp
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "all fields are mapped correctly"
        result.title() == "Ida"
        result.productionType() == ProductionType.POLISH_PISF
        result.streamingPlatforms().size() == 2
        result.streamingPlatforms().contains(StreamingPlatform.NETFLIX)
        result.streamingPlatforms().contains(StreamingPlatform.HBO)
        result.userRating() == UserRating.OUTSTANDING
        result.lastUpdate() == Instant.parse(timestamp)
    }

    def "should handle case insensitive user rating"() {
        given: "a DigiKat response with lowercase rating"
        def response = new DigiKatResponse(
            "Test Film",
            0,
            Set.of("NETFLIX"),
            "wybitny",
            Instant.now().toString()
        )

        when: "mapping to domain"
        def result = client.mapToDomain(response)

        then: "user rating is OUTSTANDING"
        result.userRating() == UserRating.OUTSTANDING
    }

    def "should send critic score via POST call"() {
        given: "a film title and critic score"
        def title = "Test Film"
        def score = 85

        when: "sending critic score"
        client.sendCriticScore(title, score)

        then: "DigiKatIntegrationException is thrown due to connection refused"
        thrown(DigiKatIntegrationException)
    }

    def "should throw DigiKatIntegrationException on sendCriticScore server error"() {
        given: "a film title and critic score"
        def title = "Another Film"
        def score = 50

        when: "sending critic score to unavailable server"
        client.sendCriticScore(title, score)

        then: "DigiKatIntegrationException is thrown"
        thrown(DigiKatIntegrationException)
    }
}
