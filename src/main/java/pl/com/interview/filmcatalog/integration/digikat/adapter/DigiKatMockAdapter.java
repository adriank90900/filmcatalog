package pl.com.interview.filmcatalog.integration.digikat.adapter;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort;
import pl.com.interview.filmcatalog.domain.film.model.ProductionType;
import pl.com.interview.filmcatalog.domain.film.model.StreamingPlatform;
import pl.com.interview.filmcatalog.domain.film.model.UserRating;


@Component
@ConditionalOnExpression("'${digikat.mode:mock}' == 'mock'")
@Slf4j
public class DigiKatMockAdapter implements DigiKatPort {

    @Override
    public DigiKatFilmData fetchFilmData(String filmTitle) {
        log.info("MOCK: Fetching film data for: {}", filmTitle);
        ProductionType productionType = determineProductionType(filmTitle);
        Set<StreamingPlatform> platforms = determinePlatforms(filmTitle);
        UserRating rating = determineRating(filmTitle);
        return new DigiKatFilmData(filmTitle, productionType, platforms, rating, Instant.now());
    }

    private ProductionType determineProductionType(String title) {
        String lowerTitle = title.toLowerCase();
        if (lowerTitle.contains("polish") || lowerTitle.contains("polski") ||
            lowerTitle.contains("ida") || lowerTitle.contains("zimna wojna")) {
            return title.length() % 2 == 0 ? ProductionType.POLISH_PISF : ProductionType.POLISH_OTHER;
        }

        return ProductionType.FOREIGN;
    }

    private Set<StreamingPlatform> determinePlatforms(String title) {
        Set<StreamingPlatform> platforms = EnumSet.noneOf(StreamingPlatform.class);
        int hash = title.hashCode() & Integer.MAX_VALUE;
        if (hash % 3 == 0) platforms.add(StreamingPlatform.NETFLIX);
        if (hash % 5 == 0) platforms.add(StreamingPlatform.YOUTUBE);
        if (hash % 7 == 0) platforms.add(StreamingPlatform.HBO);
        if (hash % 11 == 0) platforms.add(StreamingPlatform.DISNEY);

        return platforms;
    }

    private UserRating determineRating(String title) {
        Objects.requireNonNull(title, "Title cannot be null");
        int length = title.length();
        if (length > 25) return UserRating.OUTSTANDING;
        if (length > 15) return UserRating.GOOD;
        return UserRating.POOR;
    }

    @Override
    public void sendCriticScore(String filmTitle, int criticScore) {
        log.info("MOCK: sendCriticScore film={}, score={}", filmTitle, criticScore);
    }
}
