package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.DeleteFilmCommand;
import pl.com.interview.filmcatalog.application.film.port.out.FileStoragePort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.model.Film;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeleteFilmUseCase implements pl.com.interview.filmcatalog.application.film.port.in.DeleteFilmPort {
    
    private final LoadFilmPort loadFilmPort;
    private final pl.com.interview.filmcatalog.application.film.port.out.DeleteFilmPort deleteFilmPort;
    private final FileStoragePort fileStoragePort;
    
    @Override
    @Transactional
    public void delete(DeleteFilmCommand command) {
        log.info("Deleting film: {}", command.filmId());
        Film film = loadFilmPort.loadById(command.filmId())
            .orElseThrow(() -> new FilmNotFoundException(command.filmId()));
        try {
            if (fileStoragePort.fileExists(command.filmId())) {
                fileStoragePort.deleteFile(command.filmId());
            }
        } catch (Exception e) {
            log.warn("Failed to delete file for film: {}", command.filmId(), e);
        }
        deleteFilmPort.delete(command.filmId());
        log.info("Film deleted successfully: {}", command.filmId());
    }
}
