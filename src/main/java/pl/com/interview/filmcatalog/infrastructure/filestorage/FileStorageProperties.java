package pl.com.interview.filmcatalog.infrastructure.filestorage;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix = "filestorage")
@Getter
@Setter
public class FileStorageProperties {
    
    private String location = "./film-storage";
    private long maxFileSize = 1_073_741_824L;
}
