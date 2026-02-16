package pl.com.interview.filmcatalog.api.film.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateFilmRequest(
    
    @Size(max = 300, message = "Title must not exceed 300 characters")
    String title,
    
    @Size(max = 200, message = "Director must not exceed 200 characters")
    String director,
    
    @Min(value = 1888, message = "Production year must be at least 1888")
    @Max(value = 2100, message = "Production year must not exceed 2100")
    Integer productionYear
) {}
