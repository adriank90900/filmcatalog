package pl.com.interview.filmcatalog.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.com.interview.filmcatalog.domain.film.model.Film;

import java.util.List;
import java.util.UUID;


@Repository
public interface FilmJpaRepository extends JpaRepository<Film, UUID> {
    
    boolean existsByTitleAndDirectorAndProductionYear(
        String title, String director, Integer productionYear);
    
    @Query("SELECT f FROM Film f ORDER BY f.ranking.value DESC")
    List<Film> findAllOrderByRankingDesc();
    
    @Query("SELECT f FROM Film f ORDER BY f.fileSizeBytes DESC")
    List<Film> findAllOrderByFileSizeDesc();
}
