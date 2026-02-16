package pl.com.interview.filmcatalog.domain.film.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pl.com.interview.filmcatalog.domain.film.exception.FilmSizeExceededException;
import pl.com.interview.filmcatalog.domain.film.exception.InvalidFilmDataException;


@Entity
@Table(name = "films")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Film {

    private static final long MAX_FILE_SIZE_BYTES = 1_073_741_824L; // 1GB
    private static final long SMALL_FILM_THRESHOLD_BYTES = 200_000_000L; // 200MB

    @Id
    private UUID id;

    @Column(nullable = false, length = 300)
    @NotBlank
    private String title;

    @Column(nullable = false, length = 200)
    @NotBlank
    private String director;

    @Column(name = "production_year", nullable = false)
    @Min(1888)
    @Max(2100)
    private Integer productionYear;

    @Column(name = "file_size_bytes")
    @Min(1)
    private Long fileSizeBytes;

    @Embedded
    private Ranking ranking;

    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "original_file_name", length = 500)
    private String originalFileName;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "production_type", length = 20)
    private ProductionType productionType;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "film_streaming_platforms",
        joinColumns = @JoinColumn(name = "film_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "streaming_platforms")
    private Set<StreamingPlatform> streamingPlatforms = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "user_rating", length = 20)
    private UserRating userRating;

    @Column(name = "created_date", nullable = false, updatable = false)
    private Instant createdDate;

    @Column(name = "modified_date", nullable = false)
    private Instant modifiedDate;

    @Version
    private Long version;

    public static Film create(String title, String director, Integer productionYear) {
        validateFilmData(title, director, productionYear);

        Film film = new Film();
        film.id = UUID.randomUUID();
        film.title = title;
        film.director = director;
        film.productionYear = productionYear;
        film.fileSizeBytes = null;
        film.ranking = Ranking.initial();
        film.streamingPlatforms = new HashSet<>();
        film.createdDate = Instant.now();
        film.modifiedDate = Instant.now();

        return film;
    }

    public static Film create(String title, String director, Integer productionYear, Long fileSizeBytes) {
        validateFilmData(title, director, productionYear);
        validateFileSize(fileSizeBytes);

        Film film = new Film();
        film.id = UUID.randomUUID();
        film.title = title;
        film.director = director;
        film.productionYear = productionYear;
        film.fileSizeBytes = fileSizeBytes;
        film.ranking = Ranking.initial();
        film.streamingPlatforms = new HashSet<>();
        film.createdDate = Instant.now();
        film.modifiedDate = Instant.now();

        return film;
    }

    public void attachFile(String originalFileName, String contentType, Long fileSizeInBytes) {
        if (originalFileName == null || originalFileName.isBlank()) {
            throw new InvalidFilmDataException("Original file name cannot be empty");
        }
        if (contentType == null || contentType.isBlank()) {
            throw new InvalidFilmDataException("Content type cannot be empty");
        }
        if (fileSizeInBytes == null || fileSizeInBytes <= 0) {
            throw new InvalidFilmDataException("File size must be positive");
        }
        if (fileSizeInBytes > MAX_FILE_SIZE_BYTES) {
            throw new FilmSizeExceededException(
                String.format("Film size (%d bytes) exceeds maximum of 1GB (%d bytes)",
                    fileSizeInBytes, MAX_FILE_SIZE_BYTES));
        }
        
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.fileSizeBytes = fileSizeInBytes;
        this.modifiedDate = Instant.now();
    }

    public void updateMetadata(String title, String director, Integer productionYear) {
        if (title != null && !title.isBlank()) {
            this.title = title;
        }
        if (director != null && !director.isBlank()) {
            this.director = director;
        }
        if (productionYear != null) {
            if (productionYear < 1888 || productionYear > 2100) {
                throw new InvalidFilmDataException("Invalid production year: must be between 1888 and 2100");
            }
            this.productionYear = productionYear;
        }
        this.modifiedDate = Instant.now();
    }

    public void updateRanking(Ranking newRanking) {
        if (newRanking == null) {
            throw new InvalidFilmDataException("Ranking cannot be null");
        }
        this.ranking = newRanking;
        this.modifiedDate = Instant.now();
    }

    public void updateDigiKatData(ProductionType productionType,
        Set<StreamingPlatform> platforms,
        UserRating userRating) {
        this.productionType = productionType;
        this.streamingPlatforms = platforms != null ? new HashSet<>(platforms) : new HashSet<>();
        this.userRating = userRating;
        this.modifiedDate = Instant.now();
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
        this.modifiedDate = Instant.now();
    }

    public boolean isSmallFilm() {
        return fileSizeBytes != null && fileSizeBytes < SMALL_FILM_THRESHOLD_BYTES;
    }

    public boolean isPolishProduction() {
        return productionType == ProductionType.POLISH_PISF ||
            productionType == ProductionType.POLISH_OTHER;
    }

    public boolean isOnNetflix() {
        return streamingPlatforms != null &&
            streamingPlatforms.contains(StreamingPlatform.NETFLIX);
    }

    public boolean isOutstanding() {
        return userRating == UserRating.OUTSTANDING;
    }

    public Long getFileSizeInMB() {
        return fileSizeBytes != null ? fileSizeBytes / (1024 * 1024) : null;
    }

    private static void validateFilmData(String title, String director, Integer productionYear) {
        if (title == null || title.isBlank()) {
            throw new InvalidFilmDataException("Title cannot be empty");
        }
        if (director == null || director.isBlank()) {
            throw new InvalidFilmDataException("Director cannot be empty");
        }
        if (productionYear == null || productionYear < 1888 || productionYear > 2100) {
            throw new InvalidFilmDataException("Invalid production year: must be between 1888 and 2100");
        }
    }

    private static void validateFileSize(Long fileSizeBytes) {
        if (fileSizeBytes == null || fileSizeBytes <= 0) {
            throw new InvalidFilmDataException("File size must be positive");
        }
        if (fileSizeBytes > MAX_FILE_SIZE_BYTES) {
            throw new FilmSizeExceededException(
                String.format("Film size (%d bytes) exceeds maximum of 1GB (%d bytes)",
                    fileSizeBytes, MAX_FILE_SIZE_BYTES));
        }
    }
}