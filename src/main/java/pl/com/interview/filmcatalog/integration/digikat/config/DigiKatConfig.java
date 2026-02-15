package pl.com.interview.filmcatalog.integration.digikat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix = "digikat")
@Getter
@Setter
public class DigiKatConfig {
    
    private String mode = "mock";
    private String baseUrl = "https://digikat.pl";
    private int timeout = 5000;
    private Fallback fallback = new Fallback();
    
    @Getter
    @Setter
    public static class Fallback {
        private boolean enabled = true;
    }
}
