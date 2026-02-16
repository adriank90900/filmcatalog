package pl.com.interview.filmcatalog.integration.film.dto

import com.fasterxml.jackson.databind.ObjectMapper
import pl.com.interview.filmcatalog.integration.digikat.dto.DigiKatResponse
import spock.lang.Specification

class DigiKatResponseTest extends Specification {

    ObjectMapper objectMapper = new ObjectMapper()

    def "should create DigiKatResponse with all fields"() {
        given: "all response fields"
        def tytul = "Ida"
        def produkcja = 0
        def dostepnosc = Set.of("NETFLIX", "HBO_MAX")
        def ocena = "WYBITNY"
        def aktualizacja = "2024-01-15T10:30:00Z"

        when: "creating response"
        def response = new DigiKatResponse(tytul, produkcja, dostepnosc, ocena, aktualizacja)

        then: "all fields are set correctly"
        response.tytul() == tytul
        response.produkcja() == produkcja
        response.dostepnosc() == dostepnosc
        response.ocenaUzytkownikow() == ocena
        response.ostatniaAktualizacja() == aktualizacja
    }

    def "should deserialize JSON with correct field names"() {
        given: "a JSON response from DigiKat"
        def json = '''
        {
            "tytul": "Ida",
            "produkcja": 0,
            "dostepnosc": ["NETFLIX", "HBO_MAX"],
            "ocenaUzytkownikow": "WYBITNY",
            "ostatniaAktualizacja": "2024-01-15T10:30:00Z"
        }
        '''

        when: "deserializing"
        def response = objectMapper.readValue(json, DigiKatResponse.class)

        then: "all fields are mapped correctly"
        response.tytul() == "Ida"
        response.produkcja() == 0
        response.dostepnosc().size() == 2
        response.dostepnosc().contains("NETFLIX")
        response.dostepnosc().contains("HBO_MAX")
        response.ocenaUzytkownikow() == "WYBITNY"
        response.ostatniaAktualizacja() == "2024-01-15T10:30:00Z"
    }

    def "should deserialize JSON with typo in ocenaUzytkwonikow field"() {
        given: "a JSON response with typo (ocenaUzytkwonikow)"
        def json = '''
        {
            "tytul": "Test Film",
            "produkcja": 1,
            "dostepnosc": ["NETFLIX"],
            "ocenaUzytkwonikow": "DOBRY",
            "ostatniaAktualizacja": "2024-01-15T10:30:00Z"
        }
        '''

        when: "deserializing"
        def response = objectMapper.readValue(json, DigiKatResponse.class)

        then: "field is mapped correctly via JsonAlias"
        response.ocenaUzytkownikow() == "DOBRY"
    }

    def "should deserialize JSON with typo in ostaniaAktualizacja field"() {
        given: "a JSON response with typo (ostaniaAktualizacja)"
        def json = '''
        {
            "tytul": "Test Film",
            "produkcja": 1,
            "dostepnosc": ["NETFLIX"],
            "ocenaUzytkownikow": "DOBRY",
            "ostaniaAktualizacja": "2024-01-15T10:30:00Z"
        }
        '''

        when: "deserializing"
        def response = objectMapper.readValue(json, DigiKatResponse.class)

        then: "field is mapped correctly via JsonAlias"
        response.ostatniaAktualizacja() == "2024-01-15T10:30:00Z"
    }

    def "should deserialize JSON with null values"() {
        given: "a JSON response with null values"
        def json = '''
        {
            "tytul": "Test Film",
            "produkcja": null,
            "dostepnosc": null,
            "ocenaUzytkownikow": null,
            "ostatniaAktualizacja": null
        }
        '''

        when: "deserializing"
        def response = objectMapper.readValue(json, DigiKatResponse.class)

        then: "null values are handled"
        response.tytul() == "Test Film"
        response.produkcja() == null
        response.dostepnosc() == null
        response.ocenaUzytkownikow() == null
        response.ostatniaAktualizacja() == null
    }

    def "should deserialize JSON with empty streaming platforms"() {
        given: "a JSON response with empty platforms array"
        def json = '''
        {
            "tytul": "Test Film",
            "produkcja": 2,
            "dostepnosc": [],
            "ocenaUzytkownikow": "WYBITNY",
            "ostatniaAktualizacja": "2024-01-15T10:30:00Z"
        }
        '''

        when: "deserializing"
        def response = objectMapper.readValue(json, DigiKatResponse.class)

        then: "empty set is returned"
        response.dostepnosc().isEmpty()
    }

    def "should serialize DigiKatResponse to JSON"() {
        given: "a DigiKat response"
        def response = new DigiKatResponse(
            "Ida",
            0,
            Set.of("NETFLIX", "HBO_MAX"),
            "WYBITNY",
            "2024-01-15T10:30:00Z"
        )

        when: "serializing"
        def json = objectMapper.writeValueAsString(response)

        then: "JSON is created correctly"
        json.contains('"tytul":"Ida"')
        json.contains('"produkcja":0')
        json.contains('"NETFLIX"')
        json.contains('"HBO_MAX"')
        json.contains('"ocenaUzytkwonikow":"WYBITNY"')
        json.contains('"ostaniaAktualizacja":"2024-01-15T10:30:00Z"')
    }

    def "should handle record equality"() {
        given: "two identical responses"
        def response1 = new DigiKatResponse(
            "Ida",
            0,
            Set.of("NETFLIX"),
            "WYBITNY",
            "2024-01-15T10:30:00Z"
        )
        def response2 = new DigiKatResponse(
            "Ida",
            0,
            Set.of("NETFLIX"),
            "WYBITNY",
            "2024-01-15T10:30:00Z"
        )

        expect: "responses are equal"
        response1 == response2
        response1.hashCode() == response2.hashCode()
    }

    def "should handle record toString"() {
        given: "a response"
        def response = new DigiKatResponse(
            "Ida",
            0,
            Set.of("NETFLIX"),
            "WYBITNY",
            "2024-01-15T10:30:00Z"
        )

        when: "converting to string"
        def string = response.toString()

        then: "string representation contains all fields"
        string.contains("Ida")
        string.contains("NETFLIX")
        string.contains("WYBITNY")
    }
}
