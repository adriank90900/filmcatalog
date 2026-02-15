package pl.com.interview.filmcatalog.application.film.usecase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.com.interview.filmcatalog.application.film.command.ListFilmsCommand;
import pl.com.interview.filmcatalog.application.film.port.in.ListFilmsPort;
import pl.com.interview.filmcatalog.application.film.port.out.LoadFilmPort;
import pl.com.interview.filmcatalog.application.film.result.FilmListResult;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;
import pl.com.interview.filmcatalog.domain.film.model.Film;

@Service
@RequiredArgsConstructor
@Slf4j
public class ListFilmsUseCase implements ListFilmsPort {

    private final LoadFilmPort loadFilmPort;

    @Override
    @Transactional(readOnly = true)
    public FilmListResult list(ListFilmsCommand command) {
        String sortBy = normalize(command.sortBy());
        String direction = normalize(command.sortDirection());

        boolean sortBySize = "size".equals(sortBy);
        boolean asc = "asc".equals(direction);

        log.info("Listing films with sortBy={}, sortDirection={}", sortBy, direction);

        List<Film> films = sortBySize
            ? loadFilmPort.loadAllOrderByFileSizeDesc()
            : loadFilmPort.loadAllOrderByRankingDesc();

        List<FilmResult> results = films.stream()
            .map(FilmResult::from)
            .toList();

        if (asc) {
            results = new ArrayList<>(results);
            Collections.reverse(results);
        }

        String sortedBy = buildSortedBy(sortBySize, asc);

        log.info("Listed {} films sorted by {}", results.size(), sortedBy);
        return FilmListResult.of(results, sortedBy);
    }

    private static String normalize(String v) {
        return v == null ? "" : v.trim().toLowerCase();
    }

    private static String buildSortedBy(boolean sortBySize, boolean asc) {
        String key = sortBySize ? "size" : "ranking";
        return key + "-" + (asc ? "asc" : "desc");
    }
}