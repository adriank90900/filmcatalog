package pl.com.interview.filmcatalog.infrastructure.persistence.jpa;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class FilmRepositoryAdapter implements FilmRepository {
    
    private final FilmJpaRepository jpaRepository;
    
    @Override
    public Optional<Film> findById(UUID id) {
        return jpaRepository.findById(id);
    }
    
    @Override
    public List<Film> findAll() {
        return jpaRepository.findAll();
    }
    
    @Override
    public List<Film> findAllOrderByRankingDesc() {
        return jpaRepository.findAllOrderByRankingDesc();
    }
    
    @Override
    public List<Film> findAllOrderByFileSizeDesc() {
        return jpaRepository.findAllOrderByFileSizeDesc();
    }
    
    @Override
    public void save(Film film) {
        jpaRepository.save(film);
    }
    
    @Override
    public void delete(UUID id) {
        jpaRepository.deleteById(id);
    }
    
    @Override
    public boolean existsByTitleAndDirectorAndProductionYear(
            String title, String director, Integer productionYear) {
        return jpaRepository.existsByTitleAndDirectorAndProductionYear(
            title, director, productionYear);
    }
}
