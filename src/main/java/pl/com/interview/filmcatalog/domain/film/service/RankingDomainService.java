package pl.com.interview.filmcatalog.domain.film.service;

import pl.com.interview.filmcatalog.domain.film.model.Film;
import pl.com.interview.filmcatalog.domain.film.model.Ranking;

public class RankingDomainService {

    private static final int SMALL_FILM_BONUS = 100;
    private static final int POLISH_PRODUCTION_BONUS = 200;
    private static final int NETFLIX_PENALTY = 50;
    private static final int OUTSTANDING_RATING_BONUS = 100;

    public Ranking calculateRanking(Film film) {
        if (film == null) {
            throw new IllegalArgumentException("Film cannot be null");
        }

        int rankingValue = (film.isSmallFilm() ? SMALL_FILM_BONUS : 0) +
                (film.isPolishProduction() ? POLISH_PRODUCTION_BONUS : 0) -
                (film.isOnNetflix() ? NETFLIX_PENALTY : 0) +
                (film.isOutstanding() ? OUTSTANDING_RATING_BONUS : 0);

        return Ranking.of(Math.max(0, rankingValue));
    }
}