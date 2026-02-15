package pl.com.interview.filmcatalog.api.film.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SendCriticScoreRequest(
    @NotNull(message = "Critic score must not be null")
    @Min(value = 0, message = "Critic score must be at least 0")
    @Max(value = 100, message = "Critic score must be at most 100")
    Integer criticScore
) {}
