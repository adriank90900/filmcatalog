package pl.com.interview.filmcatalog.application.film.port.out;

public interface DigiKatPort {

    DigiKatFilmData fetchFilmData(String filmTitle);

    void sendCriticScore(String filmTitle, int criticScore);
}

