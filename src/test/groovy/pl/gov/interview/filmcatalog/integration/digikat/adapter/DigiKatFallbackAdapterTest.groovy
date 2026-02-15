package pl.com.interview.filmcatalog.integration.digikat.adapter

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.SpringBootConfiguration
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
import org.springframework.boot.autoconfigure.liquibase.LiquibaseAutoConfiguration
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.EnableAspectJAutoProxy
import org.spockframework.spring.SpringBean
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import pl.com.interview.filmcatalog.integration.digikat.client.DigiKatRestClient
import spock.lang.Specification
import spock.lang.Unroll

import java.time.Instant

@SpringBootTest(
    classes = TestConfig,
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
class DigiKatFallbackAdapterTest extends Specification {

    @SpringBean
    DigiKatRestClient restClient = Mock()

    @Autowired
    DigiKatPort digikatPort

    @Autowired(required = false)
    CircuitBreakerRegistry circuitBreakerRegistry

    def setup() {
        circuitBreakerRegistry?.circuitBreaker("digikat")?.reset()
    }

    def "fetchFilmData - happy path - zwraca dane z realnego klienta i deleguje 1:1"() {
        given:
        def title = "Inception"
        def expected = new DigiKatFilmData(
            title,
            ProductionType.FOREIGN,
            ([StreamingPlatform.NETFLIX] as Set),
            UserRating.OUTSTANDING,
            Instant.parse("2024-01-01T00:00:00Z")
        )

        when:
        def result = digikatPort.fetchFilmData(title)

        then:
        1 * restClient.fetchFilmData(title) >> expected

        and:
        result == expected
    }

    @Unroll("fetchFilmData - fallback przez publiczne API - #caseName")
    def "fetchFilmData - fallback - generuje spójne dane (productionType/rating/platforms) i ustawia timestamp"() {
        given:
        def before = Instant.now()

        when:
        def result = digikatPort.fetchFilmData(title)
        def after = Instant.now()

        then:
        1 * restClient.fetchFilmData(title) >> { throw new RuntimeException("API down") }

        and:
        result != null
        result.title() == title
        result.productionType() == expectedProductionType
        result.userRating() == expectedRating
        result.streamingPlatforms() != null
        result.lastUpdate() >= before && result.lastUpdate() <= after

        and:
        if (expectedPlatforms != null) {
            assert result.streamingPlatforms() == expectedPlatforms
        }

        where:
        caseName                               | title             || expectedProductionType        | expectedRating         | expectedPlatforms
        "keyword=polish (odd -> OTHER)"        | "polishx"         || ProductionType.POLISH_OTHER   | UserRating.POOR        | null
        "keyword=polski (even -> PISF)"        | "polski"          || ProductionType.POLISH_PISF    | UserRating.POOR        | null
        "keyword=ida (odd -> OTHER)"           | "Ida"             || ProductionType.POLISH_OTHER   | UserRating.POOR        | null
        "keyword=zimna wojna (even -> PISF)"   | "Zimna Wojna XX"  || ProductionType.POLISH_PISF    | UserRating.POOR        | null

        "rating boundary len=15 -> POOR"       | ("X" * 15)        || ProductionType.FOREIGN        | UserRating.POOR        | null
        "rating boundary len=16 -> GOOD"       | ("X" * 16)        || ProductionType.FOREIGN        | UserRating.GOOD        | null
        "rating boundary len=25 -> GOOD"       | ("X" * 25)        || ProductionType.FOREIGN        | UserRating.GOOD        | null
        "rating boundary len=26 -> OUTSTANDING"| ("X" * 26)        || ProductionType.FOREIGN        | UserRating.OUTSTANDING | null

        "platforms: NETFLIX+DISNEY (B=66)"     | "B"               || ProductionType.FOREIGN        | UserRating.POOR        | ([StreamingPlatform.NETFLIX, StreamingPlatform.DISNEY] as Set)
        "platforms: YOUTUBE+HBO (F=70)"        | "F"               || ProductionType.FOREIGN        | UserRating.POOR        | ([StreamingPlatform.YOUTUBE, StreamingPlatform.HBO] as Set)
    }

    def "sendCriticScore - happy path - delegates to REST client"() {
        given:
        def title = "Inception"
        def score = 85

        when:
        digikatPort.sendCriticScore(title, score)

        then:
        1 * restClient.sendCriticScore(title, score)
    }

    def "sendCriticScore - REST client throws - DigiKatIntegrationException propagated"() {
        given:
        def title = "Inception"
        def score = 85

        when:
        digikatPort.sendCriticScore(title, score)

        then:
        1 * restClient.sendCriticScore(title, score) >> { throw new RuntimeException("API down") }

        and:
        thrown(DigiKatIntegrationException)
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = [
        DataSourceAutoConfiguration,
        HibernateJpaAutoConfiguration,
        FlywayAutoConfiguration,
        LiquibaseAutoConfiguration
    ])
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class TestConfig {
        @Bean
        DigiKatPort digikatPort(DigiKatRestClient restClient) {
            return new DigiKatFallbackAdapter(restClient)
        }
    }
}
