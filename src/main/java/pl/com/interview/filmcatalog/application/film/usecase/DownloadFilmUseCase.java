package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.DownloadFilmCommand;
import pl.com.interview.filmcatalog.application.film.port.in.DownloadFilmPort;
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.application.film.result.FilmFileResult;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.model.Film;

import java.io.InputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class DownloadFilmUseCase implements DownloadFilmPort {
    
    private final LoadFilmPort loadFilmPort;
    private final FileStoragePort fileStoragePort;
    
    @Override
    @Transactional(readOnly = true)
    public FilmFileResult download(DownloadFilmCommand command) {
        log.info("Downloading film: {}", command.filmId());
        
        Film film = loadFilmPort.loadById(command.filmId())
            .orElseThrow(() -> new FilmNotFoundException(command.filmId()));
        
        InputStream fileStream = fileStoragePort.retrieveFile(command.filmId());
        String fileName = film.getTitle().replaceAll("[^a-zA-Z0-9.-]", "_") + ".mp4";
        log.info("Film file retrieved: {}", fileName);
        
        return new FilmFileResult(film.getId(), fileName, film.getFileSizeBytes(), fileStream);
    }
}
