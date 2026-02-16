package pl.com.interview.filmcatalog.api.film.controller

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT

import java.nio.file.Files
import java.nio.file.Path
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.context.annotation.Import
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.test.context.ActiveProfiles
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import pl.com.interview.filmcatalog.TestcontainersConfiguration
import pl.com.interview.filmcatalog.infrastructure.persistence.jpa.FilmJpaRepository
import spock.lang.Specification

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration)
class FilmControllerIT extends Specification {

    static final String BASE_URL = "/api/v1/films"

    @Autowired
    TestRestTemplate restTemplate

    @Autowired
    FilmJpaRepository filmJpaRepository

    def cleanup() {
        filmJpaRepository.deleteAll()
        def testFilesDir = Path.of("target/test-files")
        if (Files.exists(testFilesDir)) {
            Files.walk(testFilesDir)
                .sorted(Comparator.reverseOrder())
                .forEach { Files.deleteIfExists(it) }
        }
    }

    def "should register film with valid metadata and file"() {
        when:
        def response = registerFilm("Test Film", "Test Director", 2020, "test-movie.mp4", "test file content".bytes)

        then:
        response.statusCode == HttpStatus.CREATED
        response.body.id != null
        response.body.title == "Test Film"
        response.body.director == "Test Director"
        response.body.productionYear == 2020
        response.body.fileSizeBytes == "test file content".bytes.length
        response.body.ranking >= 0
        response.body.createdDate != null
        response.body.modifiedDate != null

        and: "film is persisted in the database"
        filmJpaRepository.findAll().size() == 1
    }

    def "should return 400 when file is empty"() {
        when:
        def response = registerFilm("Test Film", "Test Director", 2020, "empty.mp4", new byte[0], Map)

        then:
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.code == "INVALID_FILM_DATA"
    }

    def "should return 400 when metadata has blank title"() {
        when:
        def response = registerFilmWithMetadata([title: "", director: "Director", productionYear: 2020],
            "movie.mp4", "content".bytes, Map)

        then:
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.code == "VALIDATION_ERROR"
    }

    def "should return 400 when metadata has invalid production year"() {
        when:
        def response = registerFilmWithMetadata([title: "Film", director: "Director", productionYear: 1800],
            "movie.mp4", "content".bytes, Map)

        then:
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.code == "VALIDATION_ERROR"
    }

    def "should update film metadata"() {
        given:
        def created = registerFilm("Original Title", "Original Director", 2000)
        def filmId = created.body.id

        when:
        def headers = jsonHeaders()
        def updateBody = [title: "Updated Title", director: "Updated Director", productionYear: 2024]
        def response = restTemplate.exchange(
            "${BASE_URL}/${filmId}", HttpMethod.PUT,
            new HttpEntity<>(updateBody, headers), Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.title == "Updated Title"
        response.body.director == "Updated Director"
        response.body.productionYear == 2024
    }

    def "should partially update film - only title"() {
        given:
        def created = registerFilm("Original Title", "Original Director", 2000)
        def filmId = created.body.id

        when:
        def headers = jsonHeaders()
        def updateBody = [title: "New Title"]
        def response = restTemplate.exchange(
            "${BASE_URL}/${filmId}", HttpMethod.PUT,
            new HttpEntity<>(updateBody, headers), Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.title == "New Title"
        response.body.director == "Original Director"
        response.body.productionYear == 2000
    }

    def "should return 404 when updating non-existent film"() {
        given:
        def nonExistentId = UUID.randomUUID()

        when:
        def headers = jsonHeaders()
        def updateBody = [title: "Updated Title"]
        def response = restTemplate.exchange(
            "${BASE_URL}/${nonExistentId}", HttpMethod.PUT,
            new HttpEntity<>(updateBody, headers), Map)

        then:
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.code == "FILM_NOT_FOUND"
    }

    def "should return 400 when update has invalid production year"() {
        given:
        def created = registerFilm("Original Title", "Original Director", 2000)
        def filmId = created.body.id

        when:
        def headers = jsonHeaders()
        def updateBody = [productionYear: 1800]
        def response = restTemplate.exchange(
            "${BASE_URL}/${filmId}", HttpMethod.PUT,
            new HttpEntity<>(updateBody, headers), Map)

        then:
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.code == "VALIDATION_ERROR"
    }

    // ==================== Calculate Ranking (POST /api/v1/films/{id}/ranking) ====================

    def "should calculate ranking for existing film"() {
        given:
        def created = registerFilm("Test Film", "Test Director", 2020)
        def filmId = created.body.id

        when:
        def response = restTemplate.postForEntity(
            "${BASE_URL}/${filmId}/ranking", null, Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.filmId == filmId
        response.body.ranking >= 0
    }

    def "should return 404 when calculating ranking for non-existent film"() {
        given:
        def nonExistentId = UUID.randomUUID()

        when:
        def response = restTemplate.postForEntity(
            "${BASE_URL}/${nonExistentId}/ranking", null, Map)

        then:
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.code == "FILM_NOT_FOUND"
    }

    // ==================== List Films (GET /api/v1/films) ====================

    def "should list all films with default sorting"() {
        given:
        registerFilm("Film A", "Director A", 2000)
        registerFilm("Film B", "Director B", 2010)
        registerFilm("Film C", "Director C", 2020)

        when:
        def response = restTemplate.getForEntity(BASE_URL, Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.totalCount == 3
        response.body.films.size() == 3
        response.body.sortedBy == "ranking-desc"
    }

    def "should list films sorted by size ascending"() {
        given:
        registerFilm("Film A", "Director A", 2000, "a.mp4", new byte[100])
        registerFilm("Film B", "Director B", 2010, "b.mp4", new byte[200])

        when:
        def response = restTemplate.getForEntity(
            "${BASE_URL}?sortBy=size&sortDirection=asc", Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.sortedBy == "size-asc"
        response.body.totalCount == 2
    }

    def "should return empty list when no films exist"() {
        when:
        def response = restTemplate.getForEntity(BASE_URL, Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.totalCount == 0
        response.body.films.size() == 0
    }

    def "should get film details for existing film"() {
        given:
        def created = registerFilm("Detail Film", "Detail Director", 2015)
        def filmId = created.body.id

        when:
        def response = restTemplate.getForEntity("${BASE_URL}/${filmId}", Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.id == filmId
        response.body.title == "Detail Film"
        response.body.director == "Detail Director"
        response.body.productionYear == 2015
        response.body.ranking != null
        response.body.createdDate != null
        response.body.modifiedDate != null
    }

    def "should return 404 for non-existent film"() {
        given:
        def nonExistentId = UUID.randomUUID()

        when:
        def response = restTemplate.getForEntity("${BASE_URL}/${nonExistentId}", Map)

        then:
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.code == "FILM_NOT_FOUND"
    }

    def "should download film file"() {
        given:
        def fileContent = "this is a test video file content for download"
        def created = registerFilm("Download Film", "Director", 2020, "movie.mp4", fileContent.bytes)
        def filmId = created.body.id

        when:
        def response = restTemplate.getForEntity("${BASE_URL}/${filmId}/download", byte[])

        then:
        response.statusCode == HttpStatus.OK
        response.headers.getContentType() == MediaType.APPLICATION_OCTET_STREAM
        response.headers.getFirst(HttpHeaders.CONTENT_DISPOSITION) != null
        response.headers.getFirst(HttpHeaders.CONTENT_DISPOSITION).contains("attachment")
        response.body.length > 0
    }

    def "should return 404 when downloading non-existent film"() {
        given:
        def nonExistentId = UUID.randomUUID()

        when:
        def response = restTemplate.getForEntity("${BASE_URL}/${nonExistentId}/download", Map)

        then:
        response.statusCode == HttpStatus.NOT_FOUND
    }

    def "should send critic score for existing film"() {
        given:
        def created = registerFilm("Critic Film", "Director", 2020)
        def filmId = created.body.id

        when:
        def headers = jsonHeaders()
        def body = [criticScore: 85]
        def response = restTemplate.postForEntity(
            "${BASE_URL}/${filmId}/critic-score",
            new HttpEntity<>(body, headers), Map)

        then:
        response.statusCode == HttpStatus.OK
        response.body.filmId == filmId
        response.body.filmTitle == "Critic Film"
        response.body.criticScore == 85
    }

    def "should return 404 when sending critic score for non-existent film"() {
        given:
        def nonExistentId = UUID.randomUUID()

        when:
        def headers = jsonHeaders()
        def body = [criticScore: 50]
        def response = restTemplate.postForEntity(
            "${BASE_URL}/${nonExistentId}/critic-score",
            new HttpEntity<>(body, headers), Map)

        then:
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.code == "FILM_NOT_FOUND"
    }

    def "should return 400 when critic score is null"() {
        given:
        def created = registerFilm("Score Film", "Director", 2020)
        def filmId = created.body.id

        when:
        def headers = jsonHeaders()
        def body = [criticScore: null]
        def response = restTemplate.postForEntity(
            "${BASE_URL}/${filmId}/critic-score",
            new HttpEntity<>(body, headers), Map)

        then:
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.code == "VALIDATION_ERROR"
    }

    def "should return 400 when critic score exceeds 100"() {
        given:
        def created = registerFilm("Score Film", "Director", 2020)
        def filmId = created.body.id

        when:
        def headers = jsonHeaders()
        def body = [criticScore: 150]
        def response = restTemplate.postForEntity(
            "${BASE_URL}/${filmId}/critic-score",
            new HttpEntity<>(body, headers), Map)

        then:
        response.statusCode == HttpStatus.BAD_REQUEST
        response.body.code == "VALIDATION_ERROR"
    }

    // ==================== Delete Film (DELETE /api/v1/films/{id}) ====================

    def "should delete existing film"() {
        given:
        def created = registerFilm("Delete Film", "Director", 2020)
        def filmId = created.body.id

        when:
        def response = restTemplate.exchange(
            "${BASE_URL}/${filmId}", HttpMethod.DELETE, null, Void)

        then:
        response.statusCode == HttpStatus.NO_CONTENT

        and: "film is removed from the database"
        filmJpaRepository.findById(UUID.fromString(filmId)).isEmpty()
    }

    def "should return 404 when deleting non-existent film"() {
        given:
        def nonExistentId = UUID.randomUUID()

        when:
        def response = restTemplate.exchange(
            "${BASE_URL}/${nonExistentId}", HttpMethod.DELETE, null, Map)

        then:
        response.statusCode == HttpStatus.NOT_FOUND
        response.body.code == "FILM_NOT_FOUND"
    }

    private ResponseEntity<Map> registerFilm(String title, String director, Integer year,
        String fileName = "test-movie.mp4",
        byte[] fileContent = "default file content".bytes,
        Class responseType = Map) {
        def metadataMap = [title: title, director: director, productionYear: year]

        HttpHeaders metadataHeaders = new HttpHeaders()
        metadataHeaders.setContentType(MediaType.APPLICATION_JSON)
        HttpEntity<Map> metadataPart = new HttpEntity<>(metadataMap, metadataHeaders)

        ByteArrayResource fileResource = new ByteArrayResource(fileContent) {
            @Override
            String getFilename() {
                return fileName
            }
        }
        HttpHeaders fileHeaders = new HttpHeaders()
        fileHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM)
        HttpEntity<ByteArrayResource> filePart = new HttpEntity<>(fileResource, fileHeaders)

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>()
        body.add("metadata", metadataPart)
        body.add("file", filePart)

        HttpHeaders requestHeaders = new HttpHeaders()
        requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA)

        restTemplate.postForEntity(BASE_URL, new HttpEntity<>(body, requestHeaders), responseType)
    }

    private ResponseEntity<Map> registerFilmWithMetadata(Map metadataMap, String fileName,
        byte[] fileContent, Class responseType = Map) {
        HttpHeaders metadataHeaders = new HttpHeaders()
        metadataHeaders.setContentType(MediaType.APPLICATION_JSON)
        HttpEntity<Map> metadataPart = new HttpEntity<>(metadataMap, metadataHeaders)

        ByteArrayResource fileResource = new ByteArrayResource(fileContent) {
            @Override
            String getFilename() {
                return fileName
            }
        }
        HttpHeaders fileHeaders = new HttpHeaders()
        fileHeaders.setContentType(MediaType.APPLICATION_OCTET_STREAM)
        HttpEntity<ByteArrayResource> filePart = new HttpEntity<>(fileResource, fileHeaders)

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>()
        body.add("metadata", metadataPart)
        body.add("file", filePart)

        HttpHeaders requestHeaders = new HttpHeaders()
        requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA)

        restTemplate.postForEntity(BASE_URL, new HttpEntity<>(body, requestHeaders), responseType)
    }

    private static HttpHeaders jsonHeaders() {
        def headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)
        return headers
    }
}
