package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.RegisterFilmCommand;
import pl.com.interview.filmcatalog.application.film.port.in.RegisterFilmPort;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort;
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort;
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException;
import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.model.Ranking;
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService;

import java.io.ByteArrayInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegisterFilmUseCase implements RegisterFilmPort {
    
    private final SaveFilmPort saveFilmPort;
    private final DigiKatPort digiKatPort;
    private final RankingDomainService rankingService;
    private final FileStoragePort fileStoragePort;
    
    @Override
    @Transactional
    public FilmResult register(RegisterFilmCommand command) {
        log.info("Registering film: {}", command.title());
        
        Film film = Film.create(
            command.title(),
            command.director(),
            command.productionYear());
        
        if (command.hasFile()) {
            film.attachFile(command.originalFileName(), command.contentType(), command.fileSizeInBytes());

            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(command.fileContent())) {
                fileStoragePort.storeFile(film.getId(), inputStream, command.originalFileName());
            } catch (Exception e) {
                log.error("Failed to close input stream", e);
            }

            String storedPath = film.getId() + "/" + command.originalFileName();
            film.setFilePath(storedPath);
        }
        
        try {
            DigiKatFilmData digiKatData = digiKatPort.fetchFilmData(command.title());
            film.updateDigiKatData(
                digiKatData.productionType(),
                digiKatData.streamingPlatforms(),
                digiKatData.userRating());
            log.debug("DigiKat data fetched successfully for: {}", command.title());
        } catch (DigiKatIntegrationException e) {
            log.warn("DigiKat service unavailable for: {}, continuing without external data", 
                     command.title(), e);
        }
        
        Ranking ranking = rankingService.calculateRanking(film);
        film.updateRanking(ranking);
        saveFilmPort.save(film);
        
        log.info("Film registered successfully: {} with ranking: {}",
                 film.getId(), ranking.getValue());
        
        return FilmResult.from(film);
    }
}
