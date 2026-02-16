package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.RegisterFilmCommand
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService
import pl.com.interview.filmcatalog.integration.digikat.adapter.DigiKatMockAdapter
import pl.com.interview.filmcatalog.domain.film.repository.FilmInMemoryRepository
import spock.lang.Specification

class RegisterFilmUseCaseTest extends Specification {

    FilmInMemoryRepository filmRepository
    DigiKatMockAdapter digiKatAdapter
    RankingDomainService rankingService
    FileStoragePort fileStoragePort
    RegisterFilmUseCase useCase

    def setup() {
        filmRepository = new FilmInMemoryRepository()
        digiKatAdapter = new DigiKatMockAdapter()
        rankingService = new RankingDomainService()
        fileStoragePort = Mock(FileStoragePort)
        useCase = new RegisterFilmUseCase(filmRepository, digiKatAdapter, rankingService, fileStoragePort)
    }

    def cleanup() {
        filmRepository.clear()
    }

    def "should register film with file successfully"() {
        given: "a valid film registration command with file"
        def fileContent = "test video content".bytes
        def command = RegisterFilmCommand.builder()
            .title("Ida")
            .director("Paweł Pawlikowski")
            .productionYear(2013)
            .fileContent(fileContent)
            .originalFileName("ida.mp4")
            .fileSizeInBytes((long) fileContent.length)
            .contentType("video/mp4")
            .build()

        when: "registering the film"
        def result = useCase.register(command)

        then: "film is saved with correct data"
        result != null
        result.title() == "Ida"
        result.director() == "Paweł Pawlikowski"
        result.productionYear() == 2013

        and: "file metadata is attached"
        result.fileSizeBytes() == (long) fileContent.length
        result.filePath() != null
        result.filePath().endsWith("ida.mp4")

        and: "file is stored via FileStoragePort"
        1 * fileStoragePort.storeFile(_, _ as InputStream, "ida.mp4")

        and: "ranking is calculated (with file size available)"
        result.ranking() >= 0

        and: "film is persisted"
        filmRepository.size() == 1

        and: "film can be retrieved"
        def savedFilm = filmRepository.findById(result.id())
        savedFilm.isPresent()
        savedFilm.get().title == "Ida"
        savedFilm.get().fileSizeBytes == (long) fileContent.length
    }

    def "should register film without file (metadata only)"() {
        given: "a command without file data"
        def command = RegisterFilmCommand.builder()
            .title("Foreign Film")
            .director("Foreign Director")
            .productionYear(2024)
            .build()

        when: "registering"
        def result = useCase.register(command)

        then: "film is saved"
        result != null
        result.fileSizeBytes() == null

        and: "no file storage interaction"
        0 * fileStoragePort._

        and: "ranking is calculated based on DigiKat mock data"
        result.ranking() >= 0
    }

    def "should handle DigiKat service failure gracefully"() {
        given: "a mock DigiKat port that throws exception"
        def mockDigiKatPort = Mock(DigiKatPort)
        def useCaseWithMock = new RegisterFilmUseCase(
            filmRepository,
            mockDigiKatPort,
            rankingService,
            fileStoragePort
        )

        and: "a valid film command with file"
        def fileContent = "test content".bytes
        def command = RegisterFilmCommand.builder()
            .title("Film Title")
            .director("Director")
            .productionYear(2024)
            .fileContent(fileContent)
            .originalFileName("film.mp4")
            .fileSizeInBytes((long) fileContent.length)
            .contentType("video/mp4")
            .build()

        and: "DigiKat service is unavailable"
        mockDigiKatPort.fetchFilmData(_) >> { throw new DigiKatIntegrationException("Service unavailable") }

        when: "registering film"
        def result = useCaseWithMock.register(command)

        then: "film is still registered successfully with file"
        result != null
        result.title() == "Film Title"
        result.director() == "Director"
        result.productionYear() == 2024
        result.fileSizeBytes() == (long) fileContent.length
        filmRepository.size() == 1

        and: "film doesn't have DigiKat data (empty/null values)"
        result.productionType() == null
        result.streamingPlatforms() != null
        result.streamingPlatforms().isEmpty()
        result.userRating() == null

        and: "ranking is still calculated"
        result.ranking() != null
    }

    def "should register film with small file and ranking considers file size"() {
        given: "a command with a small file (simulating <200MB via metadata)"
        def fileContent = "small content".bytes
        long smallFileSize = 100_000_000L // 100MB — qualifies for small film bonus
        def command = RegisterFilmCommand.builder()
            .title("Ida")
            .director("Paweł Pawlikowski")
            .productionYear(2013)
            .fileContent(fileContent)
            .originalFileName("small.mp4")
            .fileSizeInBytes(smallFileSize)
            .contentType("video/mp4")
            .build()

        when: "registering the film"
        def result = useCase.register(command)

        then: "file is stored"
        1 * fileStoragePort.storeFile(_, _ as InputStream, "small.mp4")

        and: "film is saved with file size"
        result.fileSizeBytes() == smallFileSize

        and: "ranking considers the file size"
        result.ranking() >= 0
        filmRepository.size() == 1

        and: "the saved film has small file flag"
        def savedFilm = filmRepository.findById(result.id()).get()
        savedFilm.isSmallFilm()
    }
}
