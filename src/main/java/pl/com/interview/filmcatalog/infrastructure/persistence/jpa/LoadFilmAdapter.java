package pl.com.interview.filmcatalog.infrastructure.persistence.jpa;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class LoadFilmAdapter implements LoadFilmPort {
    
    private final FilmRepository filmRepository;
    
    @Override
    public Optional<Film> loadById(UUID filmId) {
        return filmRepository.findById(filmId);
    }

    @Override
    public List<Film> loadAll() {
        return filmRepository.findAll();
    }

    @Override
    public List<Film> loadAllOrderByRankingDesc() {
        return filmRepository.findAllOrderByRankingDesc();
    }
    
    @Override
    public List<Film> loadAllOrderByFileSizeDesc() {
        return filmRepository.findAllOrderByFileSizeDesc();
    }
}
