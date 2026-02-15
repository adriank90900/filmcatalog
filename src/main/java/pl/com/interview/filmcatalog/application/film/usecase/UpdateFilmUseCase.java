package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.UpdateFilmCommand;
import pl.com.interview.filmcatalog.application.film.port.in.UpdateFilmPort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.model.Film;

@Service
@RequiredArgsConstructor
@Slf4j
public class UpdateFilmUseCase implements UpdateFilmPort {
    
    private final LoadFilmPort loadFilmPort;
    private final SaveFilmPort saveFilmPort;
    
    @Override
    @Transactional
    public FilmResult update(UpdateFilmCommand command) {
        log.info("Updating film: {}", command.filmId());
        
        Film film = loadFilmPort.loadById(command.filmId())
            .orElseThrow(() -> new FilmNotFoundException(command.filmId()));
        
        film.updateMetadata(
            command.title(),
            command.director(),
            command.productionYear());

        saveFilmPort.save(film);
        log.info("Film updated successfully: {}", command.filmId());
        return FilmResult.from(film);
    }
}
