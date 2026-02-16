package pl.com.interview.filmcatalog.domain.film.repository

import java.util.concurrent.ConcurrentHashMap
import pl.com.interview.filmcatalog.application.film.port.out.DeleteFilmPort
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort
import pl.com.interview.filmcatalog.application.film.port.out.SaveFilmPort
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository

class FilmInMemoryRepository implements FilmRepository, LoadFilmPort, SaveFilmPort, DeleteFilmPort {

    private final Map<UUID, Film> storage = new ConcurrentHashMap<>()

    @Override
    Optional<Film> findById(UUID id) {
        return Optional.ofNullable(storage.get(id))
    }

    @Override
    Optional<Film> loadById(UUID filmId) {
        return findById(filmId)
    }

    @Override
    List<Film> findAll() {
        return new ArrayList<>(storage.values())
    }

    @Override
    List<Film> loadAll() {
        return findAll()
    }

    @Override
    List<Film> findAllOrderByRankingDesc() {
        return storage.values()
            .sort { a, b -> b.ranking.value <=> a.ranking.value }
            .toList()
    }

    @Override
    List<Film> loadAllOrderByRankingDesc() {
        return findAllOrderByRankingDesc()
    }

    @Override
    List<Film> findAllOrderByFileSizeDesc() {
        return storage.values()
            .sort { a, b -> b.fileSizeBytes <=> a.fileSizeBytes }
            .toList()
    }

    @Override
    List<Film> loadAllOrderByFileSizeDesc() {
        return findAllOrderByFileSizeDesc()
    }

    @Override
    void save(Film film) {
        storage.put(film.id, film)
    }

    @Override
    void delete(UUID id) {
        storage.remove(id)
    }

    @Override
    boolean existsByTitleAndDirectorAndProductionYear(
        String title, String director, Integer productionYear) {
        return storage.values().any { f ->
            f.title == title &&
                f.director == director &&
                f.productionYear == productionYear
        }
    }

    void clear() {
        storage.clear()
    }

    int size() {
        return storage.size()
    }
}