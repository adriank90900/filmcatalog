package pl.com.interview.filmcatalog.application.film.port.in;

import pl.com.interview.filmcatalog.application.film.command.CalculateRankingCommand;
import pl.com.interview.filmcatalog.application.film.result.RankingResult;

public interface CalculateRankingPort {
    RankingResult calculate(CalculateRankingCommand command);
}
