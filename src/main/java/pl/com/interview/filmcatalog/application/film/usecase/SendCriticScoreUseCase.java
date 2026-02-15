package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.com.interview.filmcatalog.application.film.command.SendCriticScoreCommand;
import pl.com.interview.filmcatalog.application.film.port.in.SendCriticScorePort;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.application.film.result.CriticScoreResult;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.model.Film;

@Service
@RequiredArgsConstructor
@Slf4j
public class SendCriticScoreUseCase implements SendCriticScorePort {

    private final LoadFilmPort loadFilmPort;
    private final DigiKatPort digiKatPort;

    @Override
    public CriticScoreResult send(SendCriticScoreCommand command) {
        log.info("Sending critic score for film: {}, score: {}", command.filmId(), command.criticScore());

        Film film = loadFilmPort.loadById(command.filmId())
            .orElseThrow(() -> new FilmNotFoundException(command.filmId()));

        digiKatPort.sendCriticScore(film.getTitle(), command.criticScore());

        log.info("Critic score sent for film {}: {}", command.filmId(), command.criticScore());

        return new CriticScoreResult(film.getId(), film.getTitle(), command.criticScore());
    }
}
