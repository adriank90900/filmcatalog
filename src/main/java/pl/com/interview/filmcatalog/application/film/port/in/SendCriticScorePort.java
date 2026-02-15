package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.SendCriticScoreCommand;
import pl.com.interview.filmcatalog.application.film.result.CriticScoreResult;

public interface SendCriticScorePort {
    CriticScoreResult send(SendCriticScoreCommand command);
}
