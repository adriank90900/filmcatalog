package pl.com.interview.filmcatalog.application.film.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import pl.com.interview.filmcatalog.domain.film.model.Film;


public interface LoadFilmPort {
    
    Optional<Film> loadById(UUID filmId);
    
    List<Film> loadAll();
    
    List<Film> loadAllOrderByRankingDesc();
    
    List<Film> loadAllOrderByFileSizeDesc();
}
