package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.UploadFilmFileCommand
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort
import pl.com.interview.filmcatalog.application.film.usecase.UploadFilmFileUseCase
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.exception.FilmSizeExceededException
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.model.Ranking
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService
import spock.lang.Specification
import spock.lang.Unroll

class UploadFilmFileUseCaseTest extends Specification {

    private static final long ONE_GB = 1_073_741_824L

    LoadFilmPort loadFilmPort = Mock()
    FileStoragePort fileStoragePort = Mock()
    SaveFilmPort saveFilmPort = Mock()
    RankingDomainService rankingService = Mock()

    UploadFilmFileUseCase useCase = new UploadFilmFileUseCase(loadFilmPort, fileStoragePort, saveFilmPort, rankingService)

    @Unroll
    def "uploadFile: should store bytes and persist metadata (#caseName)"() {
        given:
        def film = aFilm()
        long effectiveSize = declaredSize != null ? declaredSize : (long) fileContent.length
        def command = cmd(film.id, fileContent, originalFileName, contentType, effectiveSize)
        byte[] storedBytes = null
        def ranking = Ranking.of(100)

        when:
        def result = useCase.uploadFile(command)

        then: "load -> store -> recalculate ranking -> save"
        1 * loadFilmPort.loadById(film.id) >> Optional.of(film)

        1 * fileStoragePort.storeFile(film.id, _ as InputStream, originalFileName) >> { UUID id, InputStream is, String name ->
            storedBytes = is.bytes
            if (storageThrows) {
                throw new RuntimeException("store failed")
            }
        }

        1 * rankingService.calculateRanking(film) >> ranking

        1 * saveFilmPort.save({ Film saved ->
            assert saved.is(film)
            assert saved.originalFileName == originalFileName
            assert saved.contentType == contentType
            assert saved.filePath == "${film.id}/${originalFileName}"
            assert saved.ranking == ranking
            true
        })

        0 * _

        and: "wynik + poprawne bajty"
        storedBytes.toList() == fileContent.toList()
        result.fileSizeBytes() == effectiveSize
        result.ranking() == ranking.value

        where:
        caseName                                                  | fileContent                 | declaredSize | originalFileName | contentType  | storageThrows
        "happy-path (mały plik)"                                  | "test video content".bytes  | null         | "movie.mp4"      | "video/mp4" | false
        "happy-path (dokładnie 1GB w metadanych)"                 | "x".bytes                   | ONE_GB       | "exact1gb.mp4"   | "video/mp4" | false
        "branch: wyjątek z FileStoragePort (łapany w try/catch)"   | "content".bytes             | null         | "movie.mp4"      | "video/mp4" | true
    }

    @Unroll
    def "uploadFile: should throw #expected.simpleName and not call store/save when #caseName"() {
        given:
        def film = aFilm()
        def command = cmd(film.id, "content".bytes, "movie.mp4", "video/mp4", declaredSize)

        when:
        useCase.uploadFile(command)

        then:
        1 * loadFilmPort.loadById(film.id) >> (filmFound ? Optional.of(film) : Optional.empty())
        0 * fileStoragePort._
        0 * saveFilmPort._
        0 * rankingService._
        0 * _

        and:
        thrown(expected)

        where:
        caseName                    | filmFound | declaredSize  | expected
        "film nie istnieje"         | false     | 100L         | FilmNotFoundException
        "plik przekracza limit 1GB" | true      | ONE_GB + 1    | FilmSizeExceededException
    }

    def "should recalculate ranking after file upload"() {
        given: "a film with no file (ranking=0) and a small file (<200MB)"
        def film = aFilm()
        long smallFileSize = 100_000_000L // 100MB — qualifies for small film bonus
        def command = cmd(film.id, "small content".bytes, "small.mp4", "video/mp4", smallFileSize)
        def expectedRanking = Ranking.of(100) // small film bonus = +100

        when:
        def result = useCase.uploadFile(command)

        then: "ranking is recalculated with the new file size"
        1 * loadFilmPort.loadById(film.id) >> Optional.of(film)
        1 * fileStoragePort.storeFile(film.id, _ as InputStream, "small.mp4")
        1 * rankingService.calculateRanking({ Film f ->
            assert f.fileSizeBytes == smallFileSize
            true
        }) >> expectedRanking
        1 * saveFilmPort.save({ Film saved ->
            assert saved.ranking == expectedRanking
            assert saved.ranking.value == 100
            true
        })
        0 * _

        and: "the returned result reflects the updated ranking"
        result.ranking() == 100
        result.fileSizeBytes() == smallFileSize
    }

    private static Film aFilm() {
        Film.create("Test Film", "Director", 2024)
    }

    private static UploadFilmFileCommand cmd(UUID filmId,
        byte[] fileContent,
        String originalFileName,
        String contentType,
        long fileSizeInBytes) {
        new UploadFilmFileCommand(filmId, fileContent, originalFileName, contentType, fileSizeInBytes)
    }
}
