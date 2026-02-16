package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.DownloadFilmCommand
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort
import pl.com.interview.filmcatalog.application.film.result.FilmFileResult
import pl.com.interview.filmcatalog.application.film.usecase.DownloadFilmUseCase
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.model.Film
import spock.lang.Specification
import spock.lang.Subject
import spock.lang.Unroll

class DownloadFilmUseCaseTest extends Specification {

    LoadFilmPort loadFilmPort = Mock()
    FileStoragePort fileStoragePort = Mock()

    @Subject
    DownloadFilmUseCase useCase = new DownloadFilmUseCase(loadFilmPort, fileStoragePort)

    @Unroll
    def "should download film and return filename '#expectedFileName' for title '#title'"() {
        given: "existing film aggregate returned by LoadFilmPort (domain object, public API only)"
        Film film = Film.create(title, "Director", 2024)
        film.attachFile("source.mp4", "video/mp4", fileSizeBytes)
        def command = new DownloadFilmCommand(film.id)

        and: "file stream returned by FileStoragePort"
        InputStream stream = new ByteArrayInputStream("dummy-content".bytes)

        when: "downloading film"
        FilmFileResult result = useCase.download(command)

        then: "use-case interacts only with ports (no infra) and only once"
        1 * loadFilmPort.loadById(film.id) >> Optional.of(film)
        1 * fileStoragePort.retrieveFile(film.id) >> stream
        0 * _

        and: "returns metadata derived from domain + stream from port"
        result.filmId() == film.id
        result.fileName() == expectedFileName
        result.fileSizeBytes() == fileSizeBytes
        result.fileStream().is(stream)

        where:
        title                    | fileSizeBytes || expectedFileName
        "Test Film"              | 123L          || "Test_Film.mp4"
        "Test Film: Part 1 & 2!" | 999L          || "Test_Film__Part_1___2_.mp4"
        "Żółć"                   | 10000L        || "____.mp4"
    }

    def "should throw FilmNotFoundException when film does not exist and must not call file storage"() {
        given:
        UUID filmId = UUID.randomUUID()
        def command = new DownloadFilmCommand(filmId)

        when:
        useCase.download(command)

        then: "load is attempted"
        1 * loadFilmPort.loadById(filmId) >> Optional.empty()

        and: "file storage must NOT be called"
        0 * fileStoragePort._

        and:
        thrown(FilmNotFoundException)
    }

    def "should propagate exception from file storage port"() {
        given:
        Film film = Film.create("Test Film", "Director", 2024)
        film.attachFile("source.mp4", "video/mp4", 1L)
        def command = new DownloadFilmCommand(film.id)

        when:
        useCase.download(command)

        then: "film is loaded, then storage fails"
        1 * loadFilmPort.loadById(film.id) >> Optional.of(film)
        1 * fileStoragePort.retrieveFile(film.id) >> { throw new IllegalStateException("storage unavailable") }
        0 * _

        and:
        thrown(IllegalStateException)
    }
}
