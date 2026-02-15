package pl.com.interview.filmcatalog.integration.digikat.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Set;


public record DigiKatResponse(
    @JsonProperty("tytul")
    String tytul,

    @JsonProperty("produkcja")
    Integer produkcja,

    @JsonProperty("dostepnosc")
    Set<String> dostepnosc,

    @JsonProperty("ocenaUzytkwonikow")
    @JsonAlias({"ocenaUzytkownikow"})
    String ocenaUzytkownikow,

    @JsonProperty("ostaniaAktualizacja")
    @JsonAlias({"ostatniaAktualizacja"})
    String ostatniaAktualizacja
) {}