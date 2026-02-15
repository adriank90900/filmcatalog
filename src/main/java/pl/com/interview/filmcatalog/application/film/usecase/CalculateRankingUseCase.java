package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.CalculateRankingCommand;
import pl.com.interview.filmcatalog.application.film.port.in.CalculateRankingPort;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort;
import pl.com.interview.filmcatalog.application.film.result.RankingResult;
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.model.Ranking;
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService;

@Service
@RequiredArgsConstructor
@Slf4j
public class CalculateRankingUseCase implements CalculateRankingPort {

    private final LoadFilmPort loadFilmPort;
    private final SaveFilmPort saveFilmPort;
    private final DigiKatPort digiKatPort;
    private final RankingDomainService rankingService;

    @Override
    @Transactional
    public RankingResult calculate(CalculateRankingCommand command) {
        log.info("Calculating ranking for film: {}", command.filmId());

        Film film = loadFilmPort.loadById(command.filmId())
            .orElseThrow(() -> new FilmNotFoundException(command.filmId()));

        try {
            DigiKatFilmData digiKatData = digiKatPort.fetchFilmData(film.getTitle());
            film.updateDigiKatData(
                digiKatData.productionType(),
                digiKatData.streamingPlatforms(),
                digiKatData.userRating());
            log.debug("DigiKat data refreshed for: {}", film.getTitle());
        } catch (DigiKatIntegrationException e) {
            log.warn("DigiKat service unavailable, using existing data", e);
        }
        Ranking ranking = rankingService.calculateRanking(film);
        film.updateRanking(ranking);
        saveFilmPort.save(film);

        log.info("Ranking calculated for film {}: {}", command.filmId(), ranking.getValue());

        return new RankingResult(film.getId(), ranking.getValue());
    }
}
