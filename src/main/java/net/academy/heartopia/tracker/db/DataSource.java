package net.academy.heartopia.tracker.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSource {
    private final String url = "jdbc:sqlite:tracker.db";

    public Connection createConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }
}
