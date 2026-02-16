package pl.com.interview.filmcatalog.api.film.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pl.com.interview.filmcatalog.api.film.dto.request.RegisterFilmRequest;
import pl.com.interview.filmcatalog.api.film.dto.request.SendCriticScoreRequest;
import pl.com.interview.filmcatalog.api.film.dto.request.UpdateFilmRequest;
import pl.com.interview.filmcatalog.api.film.dto.response.CriticScoreResponse;
import pl.com.interview.filmcatalog.api.film.dto.response.FilmListResponse;
import pl.com.interview.filmcatalog.api.film.dto.response.FilmResponse;
import pl.com.interview.filmcatalog.api.film.dto.response.RankingResponse;
import pl.com.interview.filmcatalog.api.film.mapper.FilmDtoMapper;
import pl.com.interview.filmcatalog.application.film.command.CalculateRankingCommand;
import pl.com.interview.filmcatalog.application.film.command.DeleteFilmCommand;
import pl.com.interview.filmcatalog.application.film.command.DownloadFilmCommand;
import pl.com.interview.filmcatalog.application.film.command.GetFilmDetailsCommand;
import pl.com.interview.filmcatalog.application.film.command.ListFilmsCommand;
import pl.com.interview.filmcatalog.application.film.port.in.CalculateRankingPort;
import pl.com.interview.filmcatalog.application.film.port.in.DeleteFilmPort;
import pl.com.interview.filmcatalog.application.film.port.in.DownloadFilmPort;
import pl.com.interview.filmcatalog.application.film.port.in.GetFilmDetailsPort;
import pl.com.interview.filmcatalog.application.film.port.in.ListFilmsPort;
import pl.com.interview.filmcatalog.application.film.port.in.RegisterFilmPort;
import pl.com.interview.filmcatalog.application.film.port.in.SendCriticScorePort;
import pl.com.interview.filmcatalog.application.film.port.in.UpdateFilmPort;
import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException;

@RestController
@RequestMapping("/api/v1/films")
@RequiredArgsConstructor
@Slf4j
public class FilmController {

    private final RegisterFilmPort registerFilmPort;
    private final UpdateFilmPort updateFilmPort;
    private final CalculateRankingPort calculateRankingPort;
    private final SendCriticScorePort sendCriticScorePort;
    private final ListFilmsPort listFilmsPort;
    private final GetFilmDetailsPort getFilmDetailsPort;
    private final DownloadFilmPort downloadFilmPort;
    private final DeleteFilmPort deleteFilmPort;
    private final FilmDtoMapper mapper;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FilmResponse> registerFilm(
            @Valid @RequestPart("metadata") RegisterFilmRequest metadata,
            @RequestPart("file") MultipartFile file) {
        log.info("API: Registering film: {} with file: {}", metadata.title(), file.getOriginalFilename());
        if (file.isEmpty()) {
            throw new InvalidFilmDataException("File cannot be empty");
        }
        var command = mapper.toCommand(metadata, file);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapper.toResponse(registerFilmPort.register(command)));
    }

    @PutMapping("/{filmId}")
    public ResponseEntity<FilmResponse> updateFilm(@PathVariable UUID filmId,
        @Valid @RequestBody UpdateFilmRequest request) {
        log.info("API: Updating film: {}", filmId);
        return ResponseEntity.ok(
            mapper.toResponse(updateFilmPort.update(mapper.toCommand(filmId, request))));
    }

    @PostMapping("/{filmId}/ranking")
    public ResponseEntity<RankingResponse> calculateRanking(@PathVariable UUID filmId) {
        log.info("API: Calculating ranking for film: {}", filmId);
        return ResponseEntity.ok(
            mapper.toRankingResponse(calculateRankingPort.calculate(new CalculateRankingCommand(filmId))));
    }

    @GetMapping
    public ResponseEntity<FilmListResponse> listFilms(
        @RequestParam(defaultValue = "ranking") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        log.info("API: Listing films with sortBy={}, sortDirection={}", sortBy, sortDirection);
        return ResponseEntity.ok(
            mapper.toListResponse(listFilmsPort.list(new ListFilmsCommand(sortBy, sortDirection)))
        );
    }

    @GetMapping("/{filmId}")
    public ResponseEntity<FilmResponse> getFilmDetails(@PathVariable UUID filmId) {
        log.info("API: Getting details for film: {}", filmId);
        return ResponseEntity.ok(
            mapper.toResponse(getFilmDetailsPort.getDetails(new GetFilmDetailsCommand(filmId)))
        );
    }

    @GetMapping("/{filmId}/download")
    public ResponseEntity<InputStreamResource> downloadFilm(@PathVariable UUID filmId) {
        log.info("API: Downloading film: {}", filmId);

        var result = downloadFilmPort.download(new DownloadFilmCommand(filmId));
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + result.fileName() + "\"")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .contentLength(result.fileSizeBytes())
            .body(new InputStreamResource(result.fileStream()));
    }

    @PostMapping("/{filmId}/critic-score")
    public ResponseEntity<CriticScoreResponse> sendCriticScore(
            @PathVariable UUID filmId,
            @Valid @RequestBody SendCriticScoreRequest request) {
        log.info("API: Sending critic score for film: {}", filmId);
        var command = mapper.toCommand(filmId, request);
        var result = sendCriticScorePort.send(command);
        return ResponseEntity.ok(mapper.toCriticScoreResponse(result));
    }

    @DeleteMapping("/{filmId}")
    public ResponseEntity<Void> deleteFilm(@PathVariable UUID filmId) {
        log.info("API: Deleting film: {}", filmId);
        deleteFilmPort.delete(new DeleteFilmCommand(filmId));
        return ResponseEntity.noContent().build();
    }
}
