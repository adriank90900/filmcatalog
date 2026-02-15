package pl.com.interview.filmcatalog.integration.digikat.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatFilmData;
import pl.com.interview.filmcatalog.application.film.port.out.DigiKatPort;
import pl.com.interview.filmcatalog.domain.film.exception.DigiKatIntegrationException;
import pl.com.interview.filmcatalog.integration.digikat.client.DigiKatRestClient;

@Component
@ConditionalOnExpression("'${digikat.mode}' == 'real' and '${digikat.fallback.enabled:true}' == 'false'")
@RequiredArgsConstructor
@Slf4j
public class DigiKatClientAdapter implements DigiKatPort {
    
    private final DigiKatRestClient restClient;
    
    @Retryable(
        retryFor = {DigiKatIntegrationException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2.0)
    )
    @Override
    public DigiKatFilmData fetchFilmData(String filmTitle) {
        try {
            log.info("Fetching film data from DigiKat for: {}", filmTitle);
            return restClient.fetchFilmData(filmTitle);
        } catch (Exception e) {
            log.error("Failed to fetch data from DigiKat for film: {}", filmTitle, e);
            throw new DigiKatIntegrationException(
                "DigiKat service unavailable for film: " + filmTitle, e);
        }
    }
    
    @Recover
    public DigiKatFilmData recover(DigiKatIntegrationException e, String filmTitle) {
        log.error("All retry attempts exhausted for film: {}", filmTitle, e);
        throw e;
    }

    @Retryable(
        retryFor = {DigiKatIntegrationException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2.0)
    )
    @Override
    public void sendCriticScore(String filmTitle, int criticScore) {
        try {
            log.info("Sending critic score to DigiKat for: {}, score: {}", filmTitle, criticScore);
            restClient.sendCriticScore(filmTitle, criticScore);
        } catch (Exception e) {
            log.error("Failed to send critic score to DigiKat for film: {}", filmTitle, e);
            throw new DigiKatIntegrationException(
                "DigiKat service unavailable for film: " + filmTitle, e);
        }
    }

    @Recover
    public void recoverSendCriticScore(DigiKatIntegrationException e, String filmTitle, int criticScore) {
        log.error("All retry attempts exhausted for sending critic score for film: {}", filmTitle, e);
        throw e;
    }
}
