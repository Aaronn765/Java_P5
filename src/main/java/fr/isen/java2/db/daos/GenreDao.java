package fr.isen.java2.db.daos;

import fr.isen.java2.db.entities.Genre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional; // <--- N'oublie pas l'import !

public class GenreDao {

    public List<Genre> listGenres() {
        List<Genre> genres = new ArrayList<>();
        
        try (Connection connection = DataSourceFactory.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT * FROM genre")) {
            
            while (resultSet.next()) {
                Integer id = resultSet.getInt("idgenre");
                String name = resultSet.getString("name");
                Genre genre = new Genre(id, name);
                genres.add(genre);
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des genres", e);
        }
        
        return genres;
    }

    // VOICI LA MÉTHODE MODIFIÉE
    public Optional<Genre> getGenre(String name) {
        String sql = "SELECT * FROM genre WHERE name = ?";
        
        try (Connection connection = DataSourceFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            
            statement.setString(1, name);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Integer id = resultSet.getInt("idgenre");
                    String genreName = resultSet.getString("name");
                    Genre genre = new Genre(id, genreName);
                    
                    // On a trouvé, on renvoie un Optional contenant l'objet
                    return Optional.of(genre);
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération du genre: " + name, e);
        }
        
        // On n'a rien trouvé, on renvoie un Optional vide (et non null !)
        return Optional.empty();
    }

    public void addGenre(String name) {
        String sql = "INSERT INTO genre(name) VALUES(?)";
        
        try (Connection connection = DataSourceFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setString(1, name);
            statement.executeUpdate();
            
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    System.out.println("Genre ajouté avec ID: " + id);
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout du genre: " + name, e);
        }
    }
}