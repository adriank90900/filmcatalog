package pl.com.interview.filmcatalog.api.film.mapper

import org.springframework.mock.web.MockMultipartFile
import pl.com.interview.filmcatalog.api.film.dto.request.RegisterFilmRequest
import pl.com.interview.filmcatalog.api.film.dto.request.SendCriticScoreRequest
import pl.com.interview.filmcatalog.api.film.dto.request.UpdateFilmRequest
import pl.com.interview.filmcatalog.application.film.result.CriticScoreResult
import pl.com.interview.filmcatalog.application.film.result.FilmListResult
import pl.com.interview.filmcatalog.application.film.result.FilmResult
import pl.com.interview.filmcatalog.application.film.result.RankingResult
import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform
import pl.com.interview.filmcatalog.domain.film.model.UserRating
import spock.lang.Specification

import java.time.Instant

class FilmDtoMapperTest extends Specification {
    
    FilmDtoMapper mapper
    
    def setup() {
        mapper = new FilmDtoMapper()
    }
    
    def "should map RegisterFilmRequest and MultipartFile to RegisterFilmCommand"() {
        given: "a RegisterFilmRequest and a multipart file"
        def request = new RegisterFilmRequest("Test Film", "Test Director", 2024)
        def fileContent = "test video content".bytes
        def file = new MockMultipartFile("file", "movie.mp4", "video/mp4", fileContent)
        
        when: "mapping to command"
        def command = mapper.toCommand(request, file)
        
        then: "command has correct metadata values"
        command.title() == "Test Film"
        command.director() == "Test Director"
        command.productionYear() == 2024

        and: "command has correct file values"
        command.fileContent() == fileContent
        command.originalFileName() == "movie.mp4"
        command.fileSizeInBytes() == (long) fileContent.length
        command.contentType() == "video/mp4"
        command.hasFile()
    }
    
    def "should map UpdateFilmRequest to command"() {
        given: "a film id and update request"
        def filmId = UUID.randomUUID()
        def request = new UpdateFilmRequest("Updated Film", "Updated Director", 2025)
        
        when: "mapping to command"
        def command = mapper.toCommand(filmId, request)
        
        then: "command has correct values"
        command.filmId() == filmId
        command.title() == "Updated Film"
        command.director() == "Updated Director"
        command.productionYear() == 2025
    }
    
    def "should map FilmResult to response"() {
        given: "a film result"
        def filmId = UUID.randomUUID()
        def now = Instant.now()
        def result = new FilmResult(
            filmId,
            "Test Film",
            "Test Director",
            2024,
            1024L * 1024L * 500, // 500 MB
            85,
            "/path/to/file",
            ProductionType.POLISH_PISF,
            Set.of(StreamingPlatform.NETFLIX, StreamingPlatform.HBO),
            UserRating.GOOD,
            now,
            now
        )
        
        when: "mapping to response"
        def response = mapper.toResponse(result)
        
        then: "response has correct values"
        response.id() == filmId
        response.title() == "Test Film"
        response.director() == "Test Director"
        response.productionYear() == 2024
        response.fileSizeBytes() == 1024L * 1024L * 500
        response.fileSizeMB() == 500
        response.ranking() == 85
        response.filePath() == "/path/to/file"
        response.productionType() == "POLISH_PISF"
        response.streamingPlatforms().size() == 2
        response.userRating() == "GOOD"
    }
    
    def "should map FilmResult with null file size to response"() {
        given: "a film result without file"
        def filmId = UUID.randomUUID()
        def result = new FilmResult(
            filmId,
            "Test Film",
            "Test Director",
            2024,
            null,
            85,
            null,
            ProductionType.FOREIGN,
            Set.of(),
            UserRating.POOR,
            Instant.now(),
            Instant.now()
        )
        
        when: "mapping to response"
        def response = mapper.toResponse(result)
        
        then: "response has null file size"
        response.fileSizeBytes() == null
        response.fileSizeMB() == null
    }
    
    def "should map FilmListResult to response"() {
        given: "a film list result"
        def film1 = new FilmResult(
            UUID.randomUUID(),
            "Film 1",
            "Director 1",
            2023,
            null,
            90,
            null,
            ProductionType.POLISH_PISF,
            Set.of(),
            UserRating.GOOD,
            Instant.now(),
            Instant.now()
        )
        def film2 = new FilmResult(
            UUID.randomUUID(),
            "Film 2",
            "Director 2",
            2024,
            null,
            85,
            null,
            ProductionType.FOREIGN,
            Set.of(),
            UserRating.POOR,
            Instant.now(),
            Instant.now()
        )
        def listResult = new FilmListResult(List.of(film1, film2), 2, "ranking")
        
        when: "mapping to list response"
        def response = mapper.toListResponse(listResult)
        
        then: "response has correct values"
        response.films().size() == 2
        response.totalCount() == 2
        response.sortedBy() == "ranking"
    }
    
    def "should map RankingResult to response"() {
        given: "a ranking result"
        def filmId = UUID.randomUUID()
        def result = new RankingResult(filmId, 92)
        
        when: "mapping to ranking response"
        def response = mapper.toRankingResponse(result)
        
        then: "response has correct values"
        response.filmId() == filmId
        response.ranking() == 92
        response.message() == "Ranking calculated successfully"
    }
    
    def "should map SendCriticScoreRequest to command"() {
        given: "a film id and send critic score request"
        def filmId = UUID.randomUUID()
        def request = new SendCriticScoreRequest(85)
        
        when: "mapping to command"
        def command = mapper.toCommand(filmId, request)
        
        then: "command has correct values"
        command.filmId() == filmId
        command.criticScore() == 85
    }
    
    def "should map CriticScoreResult to response"() {
        given: "a critic score result"
        def filmId = UUID.randomUUID()
        def result = new CriticScoreResult(filmId, "Ida", 92)
        
        when: "mapping to critic score response"
        def response = mapper.toCriticScoreResponse(result)
        
        then: "response has correct values"
        response.filmId() == filmId
        response.filmTitle() == "Ida"
        response.criticScore() == 92
    }
}
