package pl.com.interview.filmcatalog.application.film.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.GetFilmDetailsCommand;
import pl.com.interview.filmcatalog.application.film.port.in.GetFilmDetailsPort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;
import pl.com.interview.filmcatalog.domain.film.exception.FilmNotFoundException;
import pl.com.interview.filmcatalog.domain.film.model.Film;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetFilmDetailsUseCase implements GetFilmDetailsPort {
    
    private final LoadFilmPort loadFilmPort;
    
    @Override
    @Transactional(readOnly = true)
    public FilmResult getDetails(GetFilmDetailsCommand command) {
        log.info("Getting details for film: {}", command.filmId());
        
        Film film = loadFilmPort.loadById(command.filmId())
            .orElseThrow(() -> new FilmNotFoundException(command.filmId()));
        
        return FilmResult.from(film);
    }
}
