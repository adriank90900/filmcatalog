package pl.com.interview.filmcatalog.domain.film.model

import pl.com.interview.filmcatalog.domain.film.model.ProductionType
import spock.lang.Specification

class ProductionTypeTest extends Specification {
    
    def "should have all production types"() {
        expect: "all production types exist"
        ProductionType.values().length == 3
        ProductionType.POLISH_PISF != null
        ProductionType.POLISH_OTHER != null
        ProductionType.FOREIGN != null
    }
    
    def "should convert from string"() {
        expect: "string conversion works"
        ProductionType.valueOf("POLISH_PISF") == ProductionType.POLISH_PISF
        ProductionType.valueOf("POLISH_OTHER") == ProductionType.POLISH_OTHER
        ProductionType.valueOf("FOREIGN") == ProductionType.FOREIGN
    }
}
