package pl.com.interview.filmcatalog.application.film.port.out;

import pl.com.interview.filmcatalog.domain.film.model.Film;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface LoadFilmPort {
    
    Optional<Film> loadById(UUID filmId);
    
    List<Film> loadAll();
    
    List<Film> loadAllOrderByRankingDesc();
    
    List<Film> loadAllOrderByFileSizeDesc();
}
