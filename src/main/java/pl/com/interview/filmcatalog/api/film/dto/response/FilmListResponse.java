package pl.com.interview.filmcatalog.api.film.dto.response;

import java.util.List;


public record FilmListResponse(
    List<FilmResponse> films,
    Integer totalCount,
    String sortedBy
) {}
