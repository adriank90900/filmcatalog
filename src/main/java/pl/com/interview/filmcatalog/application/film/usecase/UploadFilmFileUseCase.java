package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.UploadFilmFileCommand;
import pl.com.interview.filmcatalog.application.film.port.in.UploadFilmFilePort;
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.model.Ranking;
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService;

import java.io.ByteArrayInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class UploadFilmFileUseCase implements UploadFilmFilePort {
    
    private final LoadFilmPort loadFilmPort;
    private final FileStoragePort fileStoragePort;
    private final SaveFilmPort saveFilmPort;
    private final RankingDomainService rankingService;
    
    @Override
    @Transactional
    public FilmResult uploadFile(UploadFilmFileCommand command) {
        log.info("Uploading file for film: {}, fileName: {}", command.filmId(), command.originalFileName());
        Film film = loadFilmPort.loadById(command.filmId()).orElseThrow(() -> new FilmNotFoundException(command.filmId()));
        film.attachFile(command.originalFileName(), command.contentType(), command.fileSizeInBytes());

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(command.fileContent())) {
            fileStoragePort.storeFile(command.filmId(), inputStream, command.originalFileName());
        } catch (Exception e) {
            log.error("Failed to close input stream", e);
        }
        
        String storedPath = command.filmId() + "/" + command.originalFileName();
        film.setFilePath(storedPath);

        // Recalculate ranking now that file size is known (small film bonus depends on it)
        Ranking ranking = rankingService.calculateRanking(film);
        film.updateRanking(ranking);

        saveFilmPort.save(film);
        log.info("File uploaded successfully for film: {} with ranking: {}", command.filmId(), ranking.getValue());

        return FilmResult.from(film);
    }
}
