package fr.isen.java2.db.daos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSourceFactory {

	private DataSourceFactory() {
		throw new IllegalStateException("This is a static class that should not be instantiated");
	}

	/**
	 * @return a connection to the SQLite Database
	 * 
	 */
	public static Connection getConnection() throws SQLException {
		// Utilisation de DriverManager pour obtenir la connexion de manière générique
		return DriverManager.getConnection("jdbc:sqlite:sqlite.db");
	}
}