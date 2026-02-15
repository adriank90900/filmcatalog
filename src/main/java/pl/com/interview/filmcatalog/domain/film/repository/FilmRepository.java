package pl.com.interview.filmcatalog.domain.film.repository;

import pl.com.interview.filmcatalog.domain.film.model.Film;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FilmRepository {

    Optional<Film> findById(UUID id);

    List<Film> findAll();

    List<Film> findAllOrderByRankingDesc();

    List<Film> findAllOrderByFileSizeDesc();

    void save(Film film);

    void delete(UUID id);

    boolean existsByTitleAndDirectorAndProductionYear(
        String title, String director, Integer productionYear);
}
