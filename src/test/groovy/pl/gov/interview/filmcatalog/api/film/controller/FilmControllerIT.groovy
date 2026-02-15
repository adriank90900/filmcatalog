/*
package pl.com.interview.filmcatalog.api.film.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.RequestPostProcessor
import org.springframework.transaction.annotation.Transactional
import org.testcontainers.containers.PostgreSQLContainer
import pl.com.interview.filmcatalog.api.film.dto.request.RegisterFilmRequest
import pl.com.interview.filmcatalog.api.film.dto.request.UpdateFilmRequest
import pl.com.interview.filmcatalog.domain.film.model.Film
import pl.com.interview.filmcatalog.domain.film.repository.FilmRepository
import spock.lang.Shared
import spock.lang.Specification

import java.util.UUID

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FilmControllerIT extends Specification {

    @Shared
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test")

    static {
        postgres.start()
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl)
        registry.add("spring.datasource.username", postgres::getUsername)
        registry.add("spring.datasource.password", postgres::getPassword)
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver")
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop")
        registry.add("spring.liquibase.enabled", () -> "false")
        registry.add("digikat.mode", () -> "mock")
        registry.add("digikat.fallback.enabled", () -> "false")
        registry.add("filestorage.location", () -> "target/test-files")
    }

    @Autowired
    MockMvc mockMvc

    @Autowired
    ObjectMapper objectMapper

    @Autowired
    FilmRepository filmRepository

    def "should register film via POST endpoint"() {
        given: "a register film request"
        def request = new RegisterFilmRequest("Ida", "Paweł Pawlikowski", 2013)
        def requestJson = objectMapper.writeValueAsString(request)

        when: "posting to /api/v1/films"
        def result = mockMvc.perform(post("/api/v1/films")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestJson))

        then: "response is 201 CREATED"
        result.andExpect(status().isCreated())
            .andExpect(jsonPath('$.title').value("Ida"))
            .andExpect(jsonPath('$.director').value("Paweł Pawlikowski"))
            .andExpect(jsonPath('$.productionYear').value(2013))
            .andExpect(jsonPath('$.id').exists())
            .andExpect(jsonPath('$.ranking').exists())

        and: "film is saved in database"
        filmRepository.findAll().size() == 1
    }

    def "should update film via PUT endpoint"() {
        given: "an existing film"
        def film = Film.create("Original", "Original Director", 2020)
        filmRepository.save(film)
        def filmId = film.id

        and: "an update request"
        def updateRequest = new UpdateFilmRequest("Updated Title", "Updated Director", 2024)
        def requestJson = objectMapper.writeValueAsString(updateRequest)

        when: "putting to /api/v1/films/{id}"
        def result = mockMvc.perform(put("/api/v1/films/${filmId}")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestJson))

        then: "response is 200 OK"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.title').value("Updated Title"))
            .andExpect(jsonPath('$.director').value("Updated Director"))
            .andExpect(jsonPath('$.productionYear').value(2024))

        and: "film is updated in database"
        def updatedFilm = filmRepository.findById(filmId).get()
        updatedFilm.title == "Updated Title"
        updatedFilm.director == "Updated Director"
    }

    def "should calculate ranking via POST endpoint"() {
        given: "an existing film"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)
        def filmId = film.id

        when: "posting to /api/v1/films/{id}/ranking"
        def result = mockMvc.perform(post("/api/v1/films/${filmId}/ranking"))

        then: "response is 200 OK"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.filmId').value(filmId.toString()))
            .andExpect(jsonPath('$.ranking').exists())
    }

    def "should list films via GET endpoint"() {
        given: "multiple films in database"
        def film1 = Film.create("Film 1", "Director 1", 2020)
        def film2 = Film.create("Film 2", "Director 2", 2021)
        def film3 = Film.create("Film 3", "Director 3", 2022)
        filmRepository.save(film1)
        filmRepository.save(film2)
        filmRepository.save(film3)

        when: "getting /api/v1/films"
        def result = mockMvc.perform(get("/api/v1/films")
            .param("sortBy", "ranking")
            .param("sortDirection", "desc"))

        then: "response is 200 OK with film list"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.films').isArray())
            .andExpect(jsonPath('$.films.length()').value(3))
    }

    def "should list films with default parameters"() {
        given: "a film in database"
        def film = Film.create("Test Film", "Test Director", 2020)
        filmRepository.save(film)

        when: "getting /api/v1/films without params"
        def result = mockMvc.perform(get("/api/v1/films"))

        then: "response is 200 OK"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.films').isArray())
    }

    def "should get film details via GET endpoint"() {
        given: "an existing film"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)
        def filmId = film.id

        when: "getting /api/v1/films/{id}"
        def result = mockMvc.perform(get("/api/v1/films/${filmId}"))

        then: "response is 200 OK with film details"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.id').value(filmId.toString()))
            .andExpect(jsonPath('$.title').value("Ida"))
            .andExpect(jsonPath('$.director').value("Paweł Pawlikowski"))
            .andExpect(jsonPath('$.productionYear').value(2013))
    }

    def "should upload film file via PUT endpoint"() {
        given: "an existing film"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)
        def filmId = film.id

        and: "a file to upload"
        def file = new MockMultipartFile(
            "file",
            "test-film.mp4",
            "video/mp4",
            "test video content".bytes
        )

        when: "putting file to /api/v1/films/{id}/file"
        def result = mockMvc.perform(multipart("/api/v1/films/${filmId}/file")
            .file(file)
            .with({ request ->
                request.setMethod("PUT")
                return request
            } as RequestPostProcessor))

        then: "response is 200 OK"
        result.andExpect(status().isOk())
            .andExpect(jsonPath('$.filePath').exists())
            .andExpect(jsonPath('$.fileSizeBytes').exists())
    }

    def "should reject empty file upload"() {
        given: "an existing film"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)
        def filmId = film.id

        and: "an empty file"
        def file = new MockMultipartFile(
            "file",
            "empty.mp4",
            "video/mp4",
            new byte[0]
        )

        when: "putting empty file"
        def result = mockMvc.perform(multipart("/api/v1/films/${filmId}/file")
            .file(file)
            .with({ request ->
                request.setMethod("PUT")
                return request
            } as RequestPostProcessor))

        then: "response is 400 BAD REQUEST"
        result.andExpect(status().isBadRequest())
    }

    def "should download film via GET endpoint"() {
        given: "an existing film with file"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)
        def filmId = film.id

        and: "file is uploaded"
        def fileContent = "test video content".bytes
        def file = new MockMultipartFile("file", "test.mp4", "video/mp4", fileContent)
        mockMvc.perform(multipart("/api/v1/films/${filmId}/file")
            .file(file)
            .with({ request ->
                request.setMethod("PUT")
                return request
            } as RequestPostProcessor))

        when: "getting /api/v1/films/{id}/download"
        def result = mockMvc.perform(get("/api/v1/films/${filmId}/download"))

        then: "response is 200 OK with file"
        result.andExpect(status().isOk())
            .andExpect(header().exists("Content-Disposition"))
            .andExpect(header().string("Content-Type", "application/octet-stream"))
    }

    def "should delete film via DELETE endpoint"() {
        given: "an existing film"
        def film = Film.create("Ida", "Paweł Pawlikowski", 2013)
        filmRepository.save(film)
        def filmId = film.id

        when: "deleting /api/v1/films/{id}"
        def result = mockMvc.perform(delete("/api/v1/films/${filmId}"))

        then: "response is 204 NO CONTENT"
        result.andExpect(status().isNoContent())

        and: "film is deleted from database"
        !filmRepository.findById(filmId).isPresent()
    }

    def "should return 404 when film not found"() {
        given: "a non-existent film id"
        def nonExistentId = UUID.randomUUID()

        when: "getting film details"
        def result = mockMvc.perform(get("/api/v1/films/${nonExistentId}"))

        then: "response is 404 NOT FOUND"
        result.andExpect(status().isNotFound())
    }

    def "should return 400 for invalid film data"() {
        given: "an invalid register request"
        def invalidJson = '{"title": "", "director": "", "productionYear": 1800}'

        when: "posting invalid data"
        def result = mockMvc.perform(post("/api/v1/films")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))

        then: "response is 400 BAD REQUEST"
        result.andExpect(status().isBadRequest())
    }

    def "should handle validation errors"() {
        given: "a request with missing required fields"
        def invalidJson = '{}'

        when: "posting incomplete data"
        def result = mockMvc.perform(post("/api/v1/films")
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))

        then: "response is 400 BAD REQUEST"
        result.andExpect(status().isBadRequest())
    }
}
*/
