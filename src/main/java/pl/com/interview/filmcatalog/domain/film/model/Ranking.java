package pl.com.interview.filmcatalog.domain.film.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Ranking {
    
    @Column(nullable = false)
    private Integer value;
    
    public static Ranking initial() {
        return new Ranking(0);
    }
    
    public static Ranking of(Integer value) {
        if (value == null || value < 0) {
            throw new IllegalArgumentException("Ranking cannot be null or negative");
        }
        return new Ranking(value);
    }
}
