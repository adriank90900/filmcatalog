package pl.com.interview.filmcatalog.domain.film.model

import pl.com.interview.filmcatalog.domain.film.exception.FilmSizeExceededException
import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.Ranking
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import spock.lang.Specification
import spock.lang.Unroll

class FilmTest extends Specification {

    private static final long MAX_FILE_SIZE_BYTES = 1_073_741_824L
    private static final long SMALL_FILM_THRESHOLD_BYTES = 200_000_000L

    @Unroll
    def "create() should initialize film correctly (year=#year, fileSize=#fileSizeBytes)"() {
        when:
        def film = (fileSizeBytes == null)
            ? Film.create(title, director, year)
            : Film.create(title, director, year, fileSizeBytes)

        then:
        film != null
        film.id != null
        film.title == title
        film.director == director
        film.productionYear == year
        film.fileSizeBytes == fileSizeBytes

        and: "defaults"
        film.ranking != null
        film.ranking.value == 0
        film.createdDate != null
        film.modifiedDate != null
        film.streamingPlatforms != null
        film.streamingPlatforms.isEmpty()

        where:
        title | director            | year | fileSizeBytes
        "Ida" | "Paweł Pawlikowski" | 1888 | null
        "Ida" | "Paweł Pawlikowski" | 2100 | MAX_FILE_SIZE_BYTES
    }

    @Unroll
    def "create() should reject invalid film data (title=#title, director=#director, year=#year)"() {
        when:
        Film.create(title, director, year)

        then:
        def ex = thrown(InvalidFilmDataException)
        ex.message.contains(expectedMessage)

        where:
        title   | director | year  || expectedMessage
        null    | "Dir"    | 2024  || "Title cannot be empty"
        "   "   | "Dir"    | 2024  || "Title cannot be empty"
        "Title" | null     | 2024  || "Director cannot be empty"
        "Title" | "   "    | 2024  || "Director cannot be empty"
        "Title" | "Dir"    | null  || "Invalid production year"
        "Title" | "Dir"    | 1887  || "Invalid production year"
        "Title" | "Dir"    | 2101  || "Invalid production year"
    }

    @Unroll
    def "create(4 args) should validate file size: #fileSizeBytes"() {
        when:
        Film.create("Title", "Director", 2024, fileSizeBytes)

        then:
        def ex = thrown(expectedException)
        ex.message.contains(expectedMessage)

        where:
        fileSizeBytes               || expectedException            | expectedMessage
        null                        || InvalidFilmDataException     | "File size must be positive"
        0L                          || InvalidFilmDataException     | "File size must be positive"
        -1L                         || InvalidFilmDataException     | "File size must be positive"
        (MAX_FILE_SIZE_BYTES + 1L)  || FilmSizeExceededException    | "exceeds maximum of 1GB"
    }

    @Unroll
    def "attachFile() should reject invalid input (name=#name, type=#type, size=#size)"() {
        given:
        def film = Film.create("Title", "Director", 2024)

        when:
        film.attachFile(name, type, size)

        then:
        def ex = thrown(expectedException)
        ex.message.contains(expectedMessage)

        where:
        name        | type        | size                         || expectedException          | expectedMessage
        null        | "video/mp4"  | 1L                           || InvalidFilmDataException   | "Original file name cannot be empty"
        "   "       | "video/mp4"  | 1L                           || InvalidFilmDataException   | "Original file name cannot be empty"
        "movie.mp4" | null         | 1L                           || InvalidFilmDataException   | "Content type cannot be empty"
        "movie.mp4" | "   "        | 1L                           || InvalidFilmDataException   | "Content type cannot be empty"
        "movie.mp4" | "video/mp4"  | null                         || InvalidFilmDataException   | "File size must be positive"
        "movie.mp4" | "video/mp4"  | 0L                           || InvalidFilmDataException   | "File size must be positive"
        "movie.mp4" | "video/mp4"  | -1L                          || InvalidFilmDataException   | "File size must be positive"
        "movie.mp4" | "video/mp4"  | (MAX_FILE_SIZE_BYTES + 1L)   || FilmSizeExceededException  | "exceeds maximum of 1GB"
    }

    // ==================== updateMetadata ====================

    def "updateMetadata() should update only non-blank/non-null values and validate year"() {
        given:
        def film = Film.create("Original", "Original Director", 2020)

        when: "update only title"
        film.updateMetadata("New Title", null, null)

        then:
        film.title == "New Title"
        film.director == "Original Director"
        film.productionYear == 2020

        when: "blank title ignored, director and year updated"
        film.updateMetadata("   ", "New Director", 2024)

        then:
        film.title == "New Title"
        film.director == "New Director"
        film.productionYear == 2024

        when: "blank director ignored"
        film.updateMetadata(null, "   ", null)

        then:
        film.director == "New Director"

        when: "year boundaries are accepted"
        film.updateMetadata(null, null, 1888)
        film.updateMetadata(null, null, 2100)

        then:
        film.productionYear == 2100

        when: "invalid year rejected"
        film.updateMetadata(null, null, 1887)

        then:
        def ex = thrown(InvalidFilmDataException)
        ex.message.contains("Invalid production year")
    }

    def "mutators should update ranking, DigiKat data and file path (incl. nulls + defensive copy)"() {
        given:
        def film = Film.create("Title", "Director", 2024)

        when: "update ranking"
        film.updateRanking(Ranking.of(250))

        then:
        film.ranking.value == 250

        when: "reject null ranking"
        film.updateRanking(null)

        then:
        def ex = thrown(InvalidFilmDataException)
        ex.message.contains("Ranking cannot be null")

        when: "DigiKat data - defensive copy"
        def platforms = ([StreamingPlatform.NETFLIX] as Set)
        film.updateDigiKatData(ProductionType.FOREIGN, platforms, UserRating.GOOD)
        platforms.add(StreamingPlatform.HBO)

        then:
        film.productionType == ProductionType.FOREIGN
        film.userRating == UserRating.GOOD
        film.streamingPlatforms.contains(StreamingPlatform.NETFLIX)
        !film.streamingPlatforms.contains(StreamingPlatform.HBO)

        when: "null platforms -> empty set"
        film.updateDigiKatData(ProductionType.POLISH_PISF, null, UserRating.POOR)

        then:
        film.streamingPlatforms != null
        film.streamingPlatforms.isEmpty()

        when: "file path can be set and cleared"
        film.setFilePath("/storage/films/movie.mp4")
        film.setFilePath(null)

        then:
        film.filePath == null
    }

    @Unroll
    def "file size queries should work (bytes=#bytes)"() {
        given:
        def film = Film.create("Title", "Director", 2024)

        when:
        if (bytes != null) {
            film.attachFile("movie.mp4", "video/mp4", bytes)
        }

        then:
        film.isSmallFilm() == expectedSmall
        film.getFileSizeInMB() == expectedMB

        and: "attachFile success path stores metadata"
        film.originalFileName == (bytes != null ? "movie.mp4" : null)
        film.contentType == (bytes != null ? "video/mp4" : null)

        where:
        bytes                             || expectedSmall | expectedMB
        null                              || false         | null
        1_048_576L                        || true          | 1L
        180_000_000L                      || true          | 171L
        (SMALL_FILM_THRESHOLD_BYTES - 1L) || true          | 190L
        SMALL_FILM_THRESHOLD_BYTES        || false         | 190L
        500_000_000L                      || false         | 476L
        MAX_FILE_SIZE_BYTES               || false         | 1024L
    }

    @Unroll
    def "flag queries should work (productionType=#productionType, platforms=#platforms, rating=#rating)"() {
        given:
        def film = Film.create("Title", "Director", 2024)
        film.updateDigiKatData(productionType, platforms, rating)

        expect:
        film.isPolishProduction() == expectedPolish
        film.isOnNetflix() == expectedNetflix
        film.isOutstanding() == expectedOutstanding

        where:
        productionType              | platforms                                                          | rating                 || expectedPolish | expectedNetflix | expectedOutstanding
        ProductionType.POLISH_PISF  | ([StreamingPlatform.NETFLIX] as Set)                              | UserRating.OUTSTANDING || true           | true            | true
        ProductionType.POLISH_OTHER | ([StreamingPlatform.HBO] as Set)                                  | UserRating.GOOD        || true           | false           | false
        ProductionType.FOREIGN      | ([StreamingPlatform.NETFLIX, StreamingPlatform.HBO] as Set)        | UserRating.GOOD        || false          | true            | false
        null                        | null                                                               | null                  || false          | false           | false
    }

    def "isOnNetflix() should be false when streamingPlatforms is null (optional branch-coverage test)"() {
        given:
        def film = Film.create("Title", "Director", 2024)

        and: "force an impossible state via reflection"
        def field = Film.class.getDeclaredField("streamingPlatforms")
        field.setAccessible(true)
        field.set(film, null)

        expect:
        !film.isOnNetflix()
    }
}
