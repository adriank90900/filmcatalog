package pl.com.interview.filmcatalog.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import pl.com.interview.filmcatalog.domain.film.service.RankingDomainService;

@Configuration
@EnableRetry
public class ApplicationConfig {

    @Bean
    public RankingDomainService rankingDomainService() {
        return new RankingDomainService();
    }
}
