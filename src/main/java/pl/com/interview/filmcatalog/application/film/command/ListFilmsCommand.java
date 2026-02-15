package pl.com.interview.filmcatalog.application.film.command;


public record ListFilmsCommand(
    String sortBy,
    String sortDirection
) {
    public ListFilmsCommand {
        sortBy = sortBy != null ? sortBy : "ranking";
        sortDirection = sortDirection != null ? sortDirection : "desc";
    }
}
