package pl.com.interview.filmcatalog.integration.film.adapter

import java.lang.reflect.Method
import java.time.Instant
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import pl.com.interview.filmcatalog.integration.digikat.adapter.DigiKatFallbackAdapter
import pl.com.interview.filmcatalog.integration.digikat.client.DigiKatRestClient
import spock.lang.Specification

class DigiKatFallbackAdapterTest extends Specification {

    DigiKatRestClient restClient
    DigiKatFallbackAdapter adapter

    def setup() {
        restClient = Mock()
        adapter = new DigiKatFallbackAdapter(restClient)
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

    def "should throw DigiKatIntegrationException when restClient fetchFilmData throws"() {
        given: "a film title"
        def title = "Test Film"
        restClient.fetchFilmData(title) >> { throw new RuntimeException("Connection error") }

        when: "fetching film data"
        adapter.fetchFilmData(title)

        then: "exception is thrown"
        def ex = thrown(DigiKatIntegrationException)
        ex.message == "Failed to get film data from DigiKat API"
    }

    def "should wrap the original exception in DigiKatIntegrationException"() {
        given: "a film title and an original exception"
        def title = "Test Film"
        def originalException = new RuntimeException("Connection refused")
        restClient.fetchFilmData(title) >> { throw originalException }

        when: "fetching film data"
        adapter.fetchFilmData(title)

        then: "exception wraps the original"
        def ex = thrown(DigiKatIntegrationException)
        ex.cause == originalException
    }

    def "fallback should return DigiKatFilmData with the correct filmTitle"() {
        given: "the fallback method"
        def method = getFallbackMethod()
        def title = "The Matrix"

        when: "invoking fallback"
        def result = method.invoke(adapter, title, new RuntimeException("test"))

        then: "result has correct title"
        result instanceof DigiKatFilmData
        result.title() == title
    }

    def "fallback should return FOREIGN ProductionType for non-Polish title"() {
        given: "the fallback method"
        def method = getFallbackMethod()

        when: "invoking fallback with non-Polish title"
        def result = method.invoke(adapter, "The Matrix", new RuntimeException("test"))

        then: "production type is FOREIGN"
        result.productionType() == ProductionType.FOREIGN
    }

    def "fallback should return POLISH_PISF for Polish title with even length"() {
        given: "a Polish title with even length"
        def title = "Polish Films"
        def method = getFallbackMethod()

        when: "invoking fallback"
        def result = method.invoke(adapter, title, new RuntimeException("test"))

        then: "production type is POLISH_PISF"
        title.length() % 2 == 0
        result.productionType() == ProductionType.POLISH_PISF
    }

    def "fallback should return POLISH_OTHER for Polish title with odd length"() {
        given: "a Polish title with odd length"
        def title = "Film Polski"
        def method = getFallbackMethod()

        when: "invoking fallback"
        def result = method.invoke(adapter, title, new RuntimeException("test"))

        then: "production type is POLISH_OTHER"
        title.length() % 2 != 0
        result.productionType() == ProductionType.POLISH_OTHER
    }

    def "fallback should recognize Polish keyword '#keyword'"() {
        given: "the fallback method"
        def method = getFallbackMethod()

        when: "invoking fallback with title containing keyword"
        def result = method.invoke(adapter, title, new RuntimeException("test"))

        then: "production type is Polish"
        result.productionType() in [ProductionType.POLISH_PISF, ProductionType.POLISH_OTHER]

        where:
        keyword       | title
        "polish"      | "A Polish Film"
        "polski"      | "Film Polski"
        "ida"         | "Ida"
        "zimna wojna" | "Zimna Wojna"
    }

    def "fallback should return UserRating POOR for title length <= 15"() {
        given: "a short title"
        def title = "Short"
        def method = getFallbackMethod()

        when: "invoking fallback"
        def result = method.invoke(adapter, title, new RuntimeException("test"))

        then: "rating is POOR"
        title.length() <= 15
        result.userRating() == UserRating.POOR
    }

    def "fallback should return UserRating GOOD for 15 < title length <= 25"() {
        given: "a medium title"
        def title = "Medium Length Title"
        def method = getFallbackMethod()

        when: "invoking fallback"
        def result = method.invoke(adapter, title, new RuntimeException("test"))

        then: "rating is GOOD"
        title.length() > 15
        title.length() <= 25
        result.userRating() == UserRating.GOOD
    }

    def "fallback should return UserRating OUTSTANDING for title length > 25"() {
        given: "a long title"
        def title = "Very Long Title That Exceeds Twenty Five Characters"
        def method = getFallbackMethod()

        when: "invoking fallback"
        def result = method.invoke(adapter, title, new RuntimeException("test"))

        then: "rating is OUTSTANDING"
        title.length() > 25
        result.userRating() == UserRating.OUTSTANDING
    }

    def "fallback should return non-null streaming platforms"() {
        given: "the fallback method"
        def method = getFallbackMethod()

        when: "invoking fallback"
        def result = method.invoke(adapter, "Test Film", new RuntimeException("test"))

        then: "platforms are not null"
        result.streamingPlatforms() != null
    }

    def "fallback should return non-null lastUpdate timestamp"() {
        given: "the fallback method"
        def method = getFallbackMethod()

        when: "invoking fallback"
        def result = method.invoke(adapter, "Test Film", new RuntimeException("test"))

        then: "lastUpdate is not null"
        result.lastUpdate() != null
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
        ex.message == "Failed to send critic score to DigiKat API"
    }

    def "determineProductionType should return FOREIGN for non-Polish title"() {
        given: "the private method"
        def method = getPrivateMethod("determineProductionType", String)

        when: "invoking with non-Polish title"
        def result = method.invoke(adapter, "The Matrix")

        then: "result is FOREIGN"
        result == ProductionType.FOREIGN
    }

    def "determineProductionType should return POLISH_PISF for even-length Polish title"() {
        given: "the private method and even-length title"
        def method = getPrivateMethod("determineProductionType", String)
        def title = "Polish Films"

        when: "invoking"
        def result = method.invoke(adapter, title)

        then: "result is POLISH_PISF"
        title.length() % 2 == 0
        result == ProductionType.POLISH_PISF
    }

    def "determineProductionType should return POLISH_OTHER for odd-length Polish title"() {
        given: "the private method and odd-length title"
        def method = getPrivateMethod("determineProductionType", String)
        def title = "Film Polski"

        when: "invoking"
        def result = method.invoke(adapter, title)

        then: "result is POLISH_OTHER"
        title.length() % 2 != 0
        result == ProductionType.POLISH_OTHER
    }

    def "determineProductionType should recognize keyword '#keyword'"() {
        given: "the private method"
        def method = getPrivateMethod("determineProductionType", String)

        when: "invoking with title containing keyword"
        def result = method.invoke(adapter, title)

        then: "result is a Polish production type"
        result in [ProductionType.POLISH_PISF, ProductionType.POLISH_OTHER]

        where:
        keyword       | title
        "polish"      | "A Polish Film"
        "polski"      | "Film Polski"
        "ida"         | "Ida"
        "zimna wojna" | "Zimna Wojna"
    }

    def "determinePlatforms should return a non-null Set"() {
        given: "the private method"
        def method = getPrivateMethod("determinePlatforms", String)

        when: "invoking"
        def result = method.invoke(adapter, "Test Film")

        then: "result is a non-null Set"
        result != null
        result instanceof Set
    }

    def "determinePlatforms should return deterministic results for same title"() {
        given: "the private method"
        def method = getPrivateMethod("determinePlatforms", String)

        when: "invoking twice with same title"
        def result1 = method.invoke(adapter, "Test Film")
        def result2 = method.invoke(adapter, "Test Film")

        then: "results are equal"
        result1 == result2
    }

    def "determineRating should return POOR for title length <= 15"() {
        given: "the private method"
        def method = getPrivateMethod("determineRating", String)

        when: "invoking with short title"
        def result = method.invoke(adapter, "Short")

        then: "result is POOR"
        result == UserRating.POOR
    }

    def "determineRating should return GOOD for 15 < title length <= 25"() {
        given: "the private method"
        def method = getPrivateMethod("determineRating", String)

        when: "invoking with medium title"
        def result = method.invoke(adapter, "Medium Length Title")

        then: "result is GOOD"
        result == UserRating.GOOD
    }

    def "determineRating should return OUTSTANDING for title length > 25"() {
        given: "the private method"
        def method = getPrivateMethod("determineRating", String)

        when: "invoking with long title"
        def result = method.invoke(adapter, "Very Long Title That Exceeds Twenty Five Characters")

        then: "result is OUTSTANDING"
        result == UserRating.OUTSTANDING
    }

    private Method getFallbackMethod() {
        Method method = DigiKatFallbackAdapter.class.getDeclaredMethod(
            "fallbackFetchFilmData", String, Exception)
        method.setAccessible(true)
        return method
    }

    private Method getPrivateMethod(String name, Class<?>... paramTypes) {
        Method method = DigiKatFallbackAdapter.class.getDeclaredMethod(name, paramTypes)
        method.setAccessible(true)
        return method
    }
}
