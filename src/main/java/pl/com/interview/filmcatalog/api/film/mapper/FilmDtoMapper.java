package pl.com.interview.filmcatalog.api.film.mapper;

import java.io.IOException;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import pl.com.interview.filmcatalog.api.film.dto.request.RegisterFilmRequest;
import pl.com.interview.filmcatalog.api.film.dto.request.SendCriticScoreRequest;
import pl.com.interview.filmcatalog.api.film.dto.request.UpdateFilmRequest;
import pl.com.interview.filmcatalog.api.film.dto.response.CriticScoreResponse;
import pl.com.interview.filmcatalog.api.film.dto.response.FilmListResponse;
import pl.com.interview.filmcatalog.api.film.dto.response.FilmResponse;
import pl.com.interview.filmcatalog.api.film.dto.response.RankingResponse;
import pl.com.interview.filmcatalog.application.film.command.RegisterFilmCommand;
import pl.com.interview.filmcatalog.application.film.command.SendCriticScoreCommand;
import pl.com.interview.filmcatalog.application.film.command.UpdateFilmCommand;
import pl.com.interview.filmcatalog.application.film.result.CriticScoreResult;
import pl.com.interview.filmcatalog.application.film.result.FilmListResult;
import pl.com.interview.filmcatalog.application.film.result.FilmResult;
import pl.com.interview.filmcatalog.application.film.result.RankingResult;
import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException;


@Component
public class FilmDtoMapper {

    public RegisterFilmCommand toCommand(RegisterFilmRequest request, MultipartFile file) {
        try {
            return RegisterFilmCommand.builder()
                .title(request.title())
                .director(request.director())
                .productionYear(request.productionYear())
                .fileContent(file.getBytes())
                .originalFileName(file.getOriginalFilename())
                .fileSizeInBytes(file.getSize())
                .contentType(file.getContentType())
                .build();
        } catch (IOException e) {
            throw new InvalidFilmDataException("Failed to read file content: " + e.getMessage());
        }
    }

    public UpdateFilmCommand toCommand(UUID filmId, UpdateFilmRequest request) {
        return new UpdateFilmCommand(
            filmId,
            request.title(),
            request.director(),
            request.productionYear()
        );
    }

    public FilmResponse toResponse(FilmResult result) {
        return new FilmResponse(
            result.id(),
            result.title(),
            result.director(),
            result.productionYear(),
            result.fileSizeBytes(),
            result.fileSizeBytes() != null ? result.fileSizeBytes() / (1024 * 1024) : null,
            result.ranking(),
            result.filePath(),
            result.productionType() != null ? result.productionType().name() : null,
            result.streamingPlatforms() != null ?
                result.streamingPlatforms().stream()
                    .map(Enum::name)
                    .collect(Collectors.toSet()) : null,
            result.userRating() != null ? result.userRating().name() : null,
            result.createdDate(),
            result.modifiedDate()
        );
    }

    public FilmListResponse toListResponse(FilmListResult result) {
        return new FilmListResponse(
            result.films().stream()
                .map(this::toResponse)
                .toList(),
            result.totalCount(),
            result.sortedBy()
        );
    }

    public RankingResponse toRankingResponse(RankingResult result) {
        return new RankingResponse(
            result.filmId(),
            result.ranking(),
            "Ranking calculated successfully"
        );
    }

    public SendCriticScoreCommand toCommand(UUID filmId, SendCriticScoreRequest request) {
        return new SendCriticScoreCommand(filmId, request.criticScore());
    }

    public CriticScoreResponse toCriticScoreResponse(CriticScoreResult result) {
        return new CriticScoreResponse(result.filmId(), result.filmTitle(), result.criticScore());
    }
}
