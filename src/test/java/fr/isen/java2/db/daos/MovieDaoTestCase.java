package fr.isen.java2.db.daos;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.util.List;
import java.sql.Connection;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

public class MovieDaoTestCase {
    
    private MovieDao movieDao = new MovieDao();

    @BeforeEach
    public void initDb() throws Exception {
        // CORRECTION ICI : DataSourceFactory.getConnection()
        try (Connection connection = DataSourceFactory.getConnection();
             Statement stmt = connection.createStatement()) {
             
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS genre (idgenre INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT , name VARCHAR(50) NOT NULL);");
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS movie ("
                    + "idmovie INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,"
                    + "title VARCHAR(100) NOT NULL,"
                    + "release_date DATETIME NULL,"
                    + "genre_id INT NOT NULL,"
                    + "duration INT NULL,"
                    + "director VARCHAR(100) NOT NULL,"
                    + "summary MEDIUMTEXT NULL,"
                    + "CONSTRAINT genre_fk FOREIGN KEY (genre_id) REFERENCES genre (idgenre));");

            stmt.executeUpdate("DELETE FROM movie");
            stmt.executeUpdate("DELETE FROM genre");
            stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='movie'");
            stmt.executeUpdate("DELETE FROM sqlite_sequence WHERE name='genre'");

            stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (1,'Drama')");
            stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (2,'Comedy')");

            stmt.executeUpdate(
                    "INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
                            + "VALUES (1, 'Title 1', '2015-11-26 12:00:00.000', 1, 120, 'director 1', 'summary of the first movie')");
            stmt.executeUpdate(
                    "INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
                            + "VALUES (2, 'My Title 2', '2015-11-14 12:00:00.000', 2, 114, 'director 2', 'summary of the second movie')");
            stmt.executeUpdate(
                    "INSERT INTO movie(idmovie,title, release_date, genre_id, duration, director, summary) "
                            + "VALUES (3, 'Third title', '2015-12-12 12:00:00.000', 2, 176, 'director 3', 'summary of the third movie')");
        }
    }

    @Test
    public void shouldListMovies() {
        // WHEN
        List<Movie> movies = movieDao.listMovies();

        // THEN
        assertThat(movies).hasSize(3);
        Movie movie = movies.get(0);
        assertThat(movie.getTitle()).isEqualTo("Title 1");
        assertThat(movie.getGenre().getName()).isEqualTo("Drama");
    }

    @Test
    public void shouldListMoviesByGenre() {
        // WHEN
        List<Movie> movies = movieDao.listMoviesByGenre("Comedy");

        // THEN
        assertThat(movies).hasSize(2);
        assertThat(movies)
                .extracting(Movie::getTitle)
                .containsExactlyInAnyOrder("My Title 2", "Third title");
    }

    @Test
    public void shouldAddMovie() {
        // GIVEN
        Genre drama = new Genre(1, "Drama");
        Movie movie = new Movie(
                "New Movie",
                LocalDate.of(2024, 1, 1),
                drama,
                130,
                "New Director",
                "New summary"
        );

        // WHEN
        Movie savedMovie = movieDao.addMovie(movie);

        // THEN
        assertThat(savedMovie.getId()).isNotNull();
        assertThat(savedMovie.getTitle()).isEqualTo("New Movie");
        assertThat(savedMovie.getGenre().getName()).isEqualTo("Drama");
    }
}