package pl.com.interview.filmcatalog.infrastructure.persistence.jpa;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort;
import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository;

@Component
@RequiredArgsConstructor
public class SaveFilmAdapter implements SaveFilmPort {
    
    private final FilmRepository filmRepository;
    
    @Override
    public void save(Film film) {
        filmRepository.save(film);
    }
}
