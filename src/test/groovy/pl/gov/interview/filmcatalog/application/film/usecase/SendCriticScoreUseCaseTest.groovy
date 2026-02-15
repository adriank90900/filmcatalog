package pl.com.interview.filmcatalog.application.film.usecase

import pl.com.interview.filmcatalog.application.film.command.SendCriticScoreCommand
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.repository.FilmInMemoryRepository
import pl.com.interview.filmcatalog.integration.digikat.adapter.DigiKatMockAdapter
import spock.lang.Specification

class SendCriticScoreUseCaseTest extends Specification {

    FilmInMemoryRepository filmRepository
    DigiKatMockAdapter digiKatAdapter
    SendCriticScoreUseCase useCase

    def setup() {
        filmRepository = new FilmInMemoryRepository()
        digiKatAdapter = new DigiKatMockAdapter()
        useCase = new SendCriticScoreUseCase(
            filmRepository,
            digiKatAdapter
        )
    }

    def cleanup() {
        filmRepository.clear()
    }

    def "should send critic score successfully for existing film"() {
        given: "a registered film"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)

        and: "a send critic score command"
        def command = new SendCriticScoreCommand(film.id, 85)

        when: "sending critic score"
        def result = useCase.send(command)

        then: "result is returned with correct values"
        result != null
        result.filmId() == film.id
        result.filmTitle() == "Ida"
        result.criticScore() == 85
    }

    def "should throw FilmNotFoundException for non-existent film"() {
        given: "a command for non-existent film"
        def command = new SendCriticScoreCommand(UUID.randomUUID(), 75)

        when: "attempting to send critic score"
        useCase.send(command)

        then: "FilmNotFoundException is thrown"
        thrown(FilmNotFoundException)
    }

    def "should propagate DigiKatIntegrationException on failure"() {
        given: "a registered film"
        def film = Film.create("Test Film", "Director", 2024)
        filmRepository.save(film)

        and: "a mocked DigiKat adapter that throws exception"
        def failingDigiKatAdapter = Mock(DigiKatPort) {
            sendCriticScore(_, _) >> { throw new DigiKatIntegrationException("Service unavailable") }
        }
        def failingUseCase = new SendCriticScoreUseCase(
            filmRepository,
            failingDigiKatAdapter
        )

        and: "a send critic score command"
        def command = new SendCriticScoreCommand(film.id, 75)

        when: "sending critic score despite DigiKat failure"
        failingUseCase.send(command)

        then: "DigiKatIntegrationException is propagated"
        thrown(DigiKatIntegrationException)
    }

    def "should pass correct film title and critic score to DigiKatPort"() {
        given: "a registered film"
        def film = Film.create("Zimna Wojna", "Paweł Pawlikowski", 2018)
        filmRepository.save(film)

        and: "a mocked DigiKat adapter"
        def mockDigiKatAdapter = Mock(DigiKatPort)
        def mockUseCase = new SendCriticScoreUseCase(
            filmRepository,
            mockDigiKatAdapter
        )

        and: "a send critic score command"
        def command = new SendCriticScoreCommand(film.id, 92)

        when: "sending critic score"
        def result = mockUseCase.send(command)

        then: "correct film title and score are passed to DigiKatPort"
        1 * mockDigiKatAdapter.sendCriticScore("Zimna Wojna", 92)

        and: "result contains correct data"
        result.filmId() == film.id
        result.filmTitle() == "Zimna Wojna"
        result.criticScore() == 92
    }
}
