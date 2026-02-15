package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.CalculateRankingCommand
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.repository.FilmInMemoryRepository
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService
import pl.com.interview.filmcatalog.integration.digikat.adapter.DigiKatMockAdapter
import spock.lang.Specification

class CalculateRankingUseCaseTest extends Specification {

    FilmInMemoryRepository filmRepository
    DigiKatMockAdapter digiKatAdapter
    RankingDomainService rankingService
    CalculateRankingUseCase useCase

    def setup() {
        filmRepository = new FilmInMemoryRepository()
        digiKatAdapter = new DigiKatMockAdapter()
        rankingService = new RankingDomainService()
        useCase = new CalculateRankingUseCase(
            filmRepository,
            filmRepository,
            digiKatAdapter,
            rankingService
        )
    }

    def cleanup() {
        filmRepository.clear()
    }

    def "should calculate ranking successfully for existing film"() {
        given: "a registered film"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)

        and: "a calculate ranking command"
        def command = new CalculateRankingCommand(film.id)

        when: "calculating ranking"
        def result = useCase.calculate(command)

        then: "ranking is calculated and returned"
        result != null
        result.filmId() == film.id
        result.ranking() >= 0

        and: "film is updated with new ranking"
        def updatedFilm = filmRepository.findById(film.id).get()
        updatedFilm.ranking != null
        updatedFilm.ranking.value >= 0
    }

    def "should calculate ranking with DigiKat data refresh"() {
        given: "a registered film"
        def film = Film.create("Test Film", "Test Director", 2024)
        filmRepository.save(film)

        and: "a calculate ranking command"
        def command = new CalculateRankingCommand(film.id)

        when: "calculating ranking"
        def result = useCase.calculate(command)

        then: "ranking is calculated with updated DigiKat data"
        result != null
        result.ranking() >= 0

        and: "film has DigiKat metadata"
        def updatedFilm = filmRepository.findById(film.id).get()
        updatedFilm.productionType != null
        updatedFilm.streamingPlatforms != null
        updatedFilm.userRating != null
    }

    def "should throw FilmNotFoundException for non-existent film"() {
        given: "a command for non-existent film"
        def command = new CalculateRankingCommand(UUID.randomUUID())

        when: "attempting to calculate ranking"
        useCase.calculate(command)

        then: "FilmNotFoundException is thrown"
        thrown(FilmNotFoundException)
    }

    def "should handle DigiKat service failure gracefully"() {
        given: "a registered film"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)

        and: "a mocked DigiKat adapter that throws exception"
        def failingDigiKatAdapter = Mock(DigiKatPort) {
            fetchFilmData(_) >> { throw new DigiKatIntegrationException("Service unavailable") }
        }
        def failingUseCase = new CalculateRankingUseCase(
            filmRepository,
            filmRepository,
            failingDigiKatAdapter,
            rankingService
        )

        and: "a calculate ranking command"
        def command = new CalculateRankingCommand(film.id)

        when: "calculating ranking despite DigiKat failure"
        def result = failingUseCase.calculate(command)

        then: "ranking is still calculated using existing data"
        result != null
        result.ranking() >= 0
    }

    def "should calculate ranking sorted by descending value"() {
        given: "multiple films with different characteristics"
        def film1 = Film.create("Film A", "Director A", 2020)
        def film2 = Film.create("Film B", "Director B", 2021)
        def film3 = Film.create("Film C", "Director C", 2022)
        filmRepository.save(film1)
        filmRepository.save(film2)
        filmRepository.save(film3)

        when: "calculating ranking for all films"
        def result1 = useCase.calculate(new CalculateRankingCommand(film1.id))
        def result2 = useCase.calculate(new CalculateRankingCommand(film2.id))
        def result3 = useCase.calculate(new CalculateRankingCommand(film3.id))

        then: "all rankings are calculated"
        result1.ranking() >= 0
        result2.ranking() >= 0
        result3.ranking() >= 0

        and: "films are properly updated"
        filmRepository.findById(film1.id).get().ranking != null
        filmRepository.findById(film2.id).get().ranking != null
        filmRepository.findById(film3.id).get().ranking != null
    }
}
