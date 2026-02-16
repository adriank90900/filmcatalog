package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.UpdateFilmCommand
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort
import pl.com.interview.filmcatalog.application.film.usecase.UpdateFilmUseCase
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException
import pl.com.interview.filmcatalog.domain.film.model.Film
import spock.lang.Specification
import spock.lang.Unroll

class UpdateFilmUseCaseTest extends Specification {

    LoadFilmPort loadFilmPort = Mock()
    SaveFilmPort saveFilmPort = Mock()

    UpdateFilmUseCase useCase = new UpdateFilmUseCase(loadFilmPort, saveFilmPort)

    @Unroll
    def "update(): updates film and persists it (#caseDesc)"() {
        given:
        def film = Film.create(originalTitle, originalDirector, originalYear)
        if (withFile) {
            film.attachFile("movie.mp4", "video/mp4", 1_000_000L)
            film.setFilePath("path/movie.mp4")
        }

        def command = new UpdateFilmCommand(film.id, newTitle, newDirector, newYear)

        when:
        def result = useCase.update(command)

        then: "use-case orchestrates ports"
        1 * loadFilmPort.loadById(film.id) >> Optional.of(film)
        1 * saveFilmPort.save({ Film saved ->
            assert saved.is(film)
            assert saved.title == newTitle
            assert saved.director == newDirector
            assert saved.productionYear == newYear
            if (withFile) {
                assert saved.originalFileName == "movie.mp4"
                assert saved.fileSizeBytes == 1_000_000L
            }
            true
        })
        0 * _

        and: "contract: returns FilmResult built from updated aggregate"
        result.id() == film.id
        result.title() == newTitle
        result.director() == newDirector
        result.productionYear() == newYear

        if (withFile) {
            assert result.fileSizeBytes() == 1_000_000L
        }

        where:
        caseDesc             | originalTitle     | originalDirector     | originalYear || newTitle         | newDirector         | newYear | withFile
        "all fields"         | "Original Title"  | "Original Director"  | 2020         || "Updated Title"  | "Updated Director"  | 2021    | false
        "only title"         | "Original Title"  | "Director"           | 2020         || "New Title"      | "Director"          | 2020    | false
        "only director"      | "Title"           | "Original Director"  | 2020         || "Title"          | "New Director"      | 2020    | false
        "only year"          | "Title"           | "Director"           | 2020         || "Title"          | "Director"          | 2025    | false
        "with file metadata" | "Original Title"  | "Director"           | 2020         || "Updated Title"  | "Director"          | 2020    | true
    }

    @Unroll
    def "update(): fails without persisting changes (#caseDesc)"() {
        given:
        Film existingFilm = existingFilmOrNull
        UUID filmId = existingFilm?.id ?: UUID.randomUUID()

        def command = new UpdateFilmCommand(
            filmId,
            title,
            director,
            year
        )

        when:
        useCase.update(command)

        then:
        def ex = thrown(expectedException)

        and: "load is always attempted"
        1 * loadFilmPort.loadById(filmId) >> (existingFilm ? Optional.of(existingFilm) : Optional.empty())

        and: "save depends on the failure point"
        if (expectedSaveCalls == 0) {
            0 * saveFilmPort.save(_ as Film)
        } else {
            expectedSaveCalls * saveFilmPort.save({ Film saved ->
                assert saved.title == title
                assert saved.director == director
                assert saved.productionYear == year
                true
            }) >> { throw saveThrows }
        }
        0 * _

        and: "if the port throws, we propagate the same exception instance"
        if (saveThrows != null) {
            assert ex.is(saveThrows)
        }

        where:
        caseDesc                  | existingFilmOrNull                     | title           | director   | year || expectedException        | expectedSaveCalls | saveThrows
        "film not found"          | null                                   | "Title"         | "Director" | 2024 || FilmNotFoundException    | 0                 | null
        "domain validation error" | Film.create("Title", "Director", 2020) | "Title"         | "Director" | 1800 || InvalidFilmDataException | 0                 | null
        "save port exception"     | Film.create("Title", "Director", 2020) | "Updated Title" | "Director" | 2021 || RuntimeException         | 1                 | new RuntimeException("DB down")
    }
}
