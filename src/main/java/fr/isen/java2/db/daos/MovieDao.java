package fr.isen.java2.db.daos;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MovieDao {

    public List<Movie> listMovies() {
        List<Movie> movies = new ArrayList<>();

        String sql = """
            SELECT *
            FROM movie
            JOIN genre ON movie.genre_id = genre.idgenre
        """;

        try (Connection connection = DataSourceFactory.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            while (rs.next()) {
                movies.add(mapMovie(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return movies;
    }

    public List<Movie> listMoviesByGenre(String genreName) {
        List<Movie> movies = new ArrayList<>();

        String sql = """
            SELECT *
            FROM movie
            JOIN genre ON movie.genre_id = genre.idgenre
            WHERE genre.name = ?
        """;

        try (Connection connection = DataSourceFactory.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, genreName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movies.add(mapMovie(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return movies;
    }

    public Movie addMovie(Movie movie) {
        String sql = """
            INSERT INTO movie(title, release_date, genre_id, duration, director, summary)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection connection = DataSourceFactory.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, movie.getTitle());
            ps.setString(2, movie.getReleaseDate().toString());
            ps.setInt(3, movie.getGenre().getId());
            ps.setInt(4, movie.getDuration());
            ps.setString(5, movie.getDirector());
            ps.setString(6, movie.getSummary());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    movie.setId(keys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return movie;
    }

    private Movie mapMovie(ResultSet rs) throws SQLException {
        Genre genre = new Genre(
                rs.getInt("idgenre"),
                rs.getString("name")
        );

        return new Movie(
                rs.getInt("idmovie"),
                rs.getString("title"),
                LocalDate.parse(rs.getString("release_date").substring(0, 10)),
                genre,
                rs.getInt("duration"),
                rs.getString("director"),
                rs.getString("summary")
        );
    }
}