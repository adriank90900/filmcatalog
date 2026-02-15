package pl.com.interview.filmcatalog.integration.digikat.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData;
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException;
import pl.com.interview.filmcatalog.domain.film.model.ProductionType;
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform;
import pl.com.interview.filmcatalog.domain.film.model.UserRating;
import pl.com.interview.filmcatalog.integration.digikat.config.DigiKatConfig;
import pl.com.interview.filmcatalog.integration.digikat.dto.DigiKatResponse;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;


@Component
@ConditionalOnProperty(name = "digikat.mode", havingValue = "real")
@Slf4j
public class DigiKatRestClient {

    private final RestClient restClient;
    private final DigiKatConfig config;

    public DigiKatRestClient(DigiKatConfig config) {
        this.config = config;
        
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(config.getTimeout()));
        requestFactory.setReadTimeout(Duration.ofMillis(config.getTimeout()));
        
        this.restClient = RestClient.builder()
            .baseUrl(config.getBaseUrl())
            .requestFactory(requestFactory)
            .build();
    }

    public DigiKatFilmData fetchFilmData(String filmTitle) {
        try {
            DigiKatResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/ranking")
                    .queryParam("film", filmTitle)
                    .build())
                .retrieve()
                .body(DigiKatResponse.class);

            if (response == null) {
                throw new DigiKatIntegrationException("Empty response from DigiKat");
            }

            return mapToDomain(response);

        } catch (Exception e) {
            throw new DigiKatIntegrationException(
                "Failed to fetch film data from DigiKat", e);
        }
    }

    DigiKatFilmData mapToDomain(DigiKatResponse response) {
        return new DigiKatFilmData(
            response.tytul(),
            mapProductionType(response.produkcja()),
            mapStreamingPlatforms(response.dostepnosc()),
            mapUserRating(response.ocenaUzytkownikow()),
            response.ostatniaAktualizacja() != null ?
                Instant.parse(response.ostatniaAktualizacja()) : Instant.now());
    }

    ProductionType mapProductionType(Integer produkcja) {
        if (produkcja == null) return ProductionType.FOREIGN;
        return switch (produkcja) {
            case 0 -> ProductionType.POLISH_PISF;
            case 1 -> ProductionType.POLISH_OTHER;
            default -> ProductionType.FOREIGN;
        };
    }

    Set<StreamingPlatform> mapStreamingPlatforms(Set<String> dostepnosc) {
        Set<StreamingPlatform> platforms = new HashSet<>();
        if (dostepnosc == null) return platforms;

        for (String platform : dostepnosc) {
            try {
                platforms.add(StreamingPlatform.valueOf(platform.toUpperCase()));
            } catch (IllegalArgumentException e) {
                log.warn("Unknown streaming platform: {}", platform);
            }
        }
        return platforms;
    }

    UserRating mapUserRating(String ocena) {
        if (ocena == null) return UserRating.POOR;
        return switch (ocena.toUpperCase()) {
            case "WYBITNY" -> UserRating.OUTSTANDING;
            case "DOBRY" -> UserRating.GOOD;
            default -> UserRating.POOR;
        };
    }

    public void sendCriticScore(String filmTitle, int criticScore) {
        try {
            restClient.post()
                .uri(uriBuilder -> uriBuilder
                    .path("/ranking")
                    .queryParam("film", filmTitle)
                    .queryParam("ocenaKrytykow", criticScore)
                    .build())
                .retrieve()
                .toBodilessEntity();
        } catch (Exception e) {
            throw new DigiKatIntegrationException(
                "Failed to send critic score to DigiKat", e);
        }
    }
}
