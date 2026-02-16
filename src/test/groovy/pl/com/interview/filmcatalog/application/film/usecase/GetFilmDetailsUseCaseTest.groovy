package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.GetFilmDetailsCommand
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort
import pl.com.interview.filmcatalog.application.film.usecase.GetFilmDetailsUseCase
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.model.Ranking
import spock.lang.Specification
import spock.lang.Unroll

class GetFilmDetailsUseCaseTest extends Specification {

    LoadFilmPort loadFilmPort = Mock()
    GetFilmDetailsUseCase useCase = new GetFilmDetailsUseCase(loadFilmPort)

    @Unroll
    def "should return FilmResult for '#title' (ranking=#rankingValue, hasFile=#hasFile)"() {
        given: "a film aggregate prepared via public API"
        def film = Film.create(title, director, productionYear)

        if (rankingValue != null) {
            film.updateRanking(Ranking.of(rankingValue))
        }

        if (hasFile) {
            film.attachFile(fileName, fileContentType, fileSizeBytes)
            film.setFilePath(filePath)
        }

        and: "a command"
        def command = new GetFilmDetailsCommand(film.id)

        when: "getting details"
        def result = useCase.getDetails(command)

        then: "port is called once and result is mapped"
        1 * loadFilmPort.loadById(film.id) >> Optional.of(film)
        0 * _

        and:
        result != null
        result.id() == film.id
        result.title() == title
        result.director() == director
        result.productionYear() == productionYear

        and: "ranking mapping is validated only when present (keeps test stable vs domain defaults)"
        if (rankingValue != null) {
            assert result.ranking() == rankingValue.doubleValue()
        }

        and: "file metadata mapping"
        result.fileSizeBytes() == expectedFileSizeBytes

        where:
        title               | director            | productionYear | rankingValue | hasFile | fileName     | fileContentType | fileSizeBytes  | filePath             || expectedFileSizeBytes
        "Ida"               | "Paweł Pawlikowski" | 2013           | 85           | false   | null         | null            | null           | null                 || null
        "Film Without File" | "Director"          | 2024           | null         | false   | null         | null            | null           | null                 || null
        "Complete Film"     | "Complete Director" | 2024           | 95           | true    | "movie.mp4"  | "video/mp4"     | 5_000_000L     | "path/movie.mp4"     || 5_000_000L
    }

    def "should throw FilmNotFoundException when film does not exist"() {
        given:
        def filmId = UUID.randomUUID()
        def command = new GetFilmDetailsCommand(filmId)

        when:
        useCase.getDetails(command)

        then:
        1 * loadFilmPort.loadById(filmId) >> Optional.empty()
        0 * _
        thrown(FilmNotFoundException)
    }

    def "should propagate exception thrown by LoadFilmPort"() {
        given:
        def filmId = UUID.randomUUID()
        def command = new GetFilmDetailsCommand(filmId)
        def portException = new RuntimeException("load failure")

        when:
        useCase.getDetails(command)

        then:
        1 * loadFilmPort.loadById(filmId) >> { throw portException }
        0 * _
        def ex = thrown(RuntimeException)
        ex.is(portException)
    }
}
