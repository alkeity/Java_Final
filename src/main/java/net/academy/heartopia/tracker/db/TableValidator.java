package net.academy.heartopia.tracker.db;

import net.academy.heartopia.tracker.Main;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TableValidator {

    public void validateTables() throws SQLException {
        validateTimePeriodTable();
        validateWeatherTable();
        validateLocationTable();
        validateFishTypeTable();
        validateFishTable();
        validateFishTimeTable();
        validateFishWeatherTable();
    }

    public void validateTimePeriodTable() throws SQLException {
        String tableName = "time_period";
        String sqlCreate = """
                 CREATE TABLE '%s' (
                 'id' INTEGER PRIMARY KEY,
                 'title' TEXT NOT NULL,
                 'start' INTEGER NOT NULL,
                 'end' INTEGER NOT NULL
                 )
                 """.formatted(tableName);

        String sqlInsert = """
                INSERT INTO '%s' (id, title, start, end)
                 VALUES
                 (1, 'Night', 2, 8),
                 (2, 'Morning', 8, 14),
                 (3, 'Day', 14, 20),
                 (4, 'Evening', 20, 2)
                """.formatted(tableName);
        validateTable(tableName, sqlCreate, sqlInsert);
    }

    public void validateWeatherTable() throws SQLException {
        String tableName = "weather";
        String sqlCreate = """
                 CREATE TABLE '%s' (
                 'id' INTEGER PRIMARY KEY,
                 'title' TEXT NOT NULL
                 )
                 """.formatted(tableName);

        String sqlInsert = """
                INSERT INTO '%s' (id, title)
                 VALUES
                 (1, 'Sunny'),
                 (2, 'Rain'),
                 (3, 'Rainbow')
                """.formatted(tableName);
        validateTable(tableName, sqlCreate, sqlInsert);
    }

    public void validateLocationTable() throws SQLException {
        String tableName = "location";
        String sqlCreate = """
                 CREATE TABLE '%s' (
                 'id' INTEGER PRIMARY KEY,
                 'title' TEXT NOT NULL
                 )
                 """.formatted(tableName);

        String sqlInsert = """
                INSERT INTO '%s' (id, title)
                 VALUES
                 (1, 'Any lake'),
                 (2, 'Crater Lake'),
                 (3, 'Forest Lake'),
                 (4, 'Meadow Lake'),
                 (5, 'Onsen Mountain Lake'),
                 (6, 'Suburban Lake'),
                 (7, 'Any river'),
                 (8, 'Giantwood River'),
                 (9, 'Rosy River'),
                 (10, 'Shallow River'),
                 (11, 'Tranquil River'),
                 (12, 'Ocean'),
                 (13, 'East Sea'),
                 (14, 'Old Sea'),
                 (15, 'Whale Sea'),
                 (16, 'Zephyr Sea'),
                 (17, 'Sea Fishing')
                """.formatted(tableName);
        validateTable(tableName, sqlCreate, sqlInsert);
    }

    public void validateFishTypeTable() throws SQLException {
        String tableName = "fish_type";
        String sqlCreate = """
                 CREATE TABLE '%s' (
                 'id' INTEGER PRIMARY KEY,
                 'title' TEXT NOT NULL
                 )
                 """.formatted(tableName);

        String sqlInsert = """
                INSERT INTO '%s' (id, title)
                 VALUES
                 (1, 'River'),
                 (2, 'Lake'),
                 (3, 'Sea')
                """.formatted(tableName);
        validateTable(tableName, sqlCreate, sqlInsert);
    }

    public void validateFishTable() throws SQLException {
        String tableName = "fish";
        String sqlCreate = """
                 CREATE TABLE '%s' (
                 'id' INTEGER PRIMARY KEY AUTOINCREMENT,
                 'name' CHAR(150) NOT NULL UNIQUE,
                 'level' INTEGER NOT NULL,
                 'type_id' INTEGER NOT NULL,
                 'location_id' INTEGER NOT NULL,
                 'is_caught' BOOLEAN DEFAULT 0,
                 FOREIGN KEY(type_id) REFERENCES fish_type(id),
                 FOREIGN KEY(location_id) REFERENCES location(id)
                 )
                 """.formatted(tableName);

        String sqlInsert = """
                INSERT INTO '%s' (id, name, level, type_id, location_id)
                 VALUES
                 (1, 'Anglerfish', 2, 3, 17),
                 (2, 'Arctic Char', 10, 2, 3),
                 (3, 'Atlantic Mackerel', 5, 3, 15),
                 (4, 'Atlantic Pygmy Octopus', 2, 3, 16),
                 (5, 'Atlantic Salmon', 3, 3, 15),
                 (6, 'Beltfish', 1, 3, 16),
                 (7, 'Blackspot Seabream', 7, 3, 16),
                 (8, 'Blue Ero Crayfish', 8, 2, 3),
                 (9, 'Burbot', 4, 1, 11),
                 (10, 'Butterfly Koi', 4, 2, 4),
                 (11, 'Zander', 3, 1, 8)
                """.formatted(tableName);

        validateTable(tableName, sqlCreate, sqlInsert);
    }

    public void validateFishTimeTable() throws SQLException {
        String tableName = "fish_time";
        String sqlCreate = """
                 CREATE TABLE '%s' (
                 'fish_id' INTEGER NOT NULL,
                 'time_id' INTEGER NOT NULL,
                 FOREIGN KEY(fish_id) REFERENCES fish(id) ON DELETE CASCADE,
                 FOREIGN KEY(time_id) REFERENCES time_period(id) ON DELETE CASCADE
                 )
                 """.formatted(tableName);

        String sqlInsert = """
                INSERT INTO '%s' (fish_id, time_id)
                 VALUES
                 (1, 1), (1, 2), (1, 3), (1, 4),
                 (2, 2), (2, 3),
                 (3, 2), (3, 3),
                 (4, 1), (4, 2), (4, 3), (4, 4),
                 (5, 2), (5, 3), (5, 4),
                 (6, 1), (6, 2), (6, 3), (6, 4),
                 (7, 3), (7, 4),
                 (8, 3), (8, 4),
                 (9, 2), (9, 3),
                 (10, 1), (10, 2), (10, 3), (10, 4),
                 (11, 1), (11, 2), (11, 3), (11, 4)
                """.formatted(tableName);
        validateTable(tableName, sqlCreate, sqlInsert);
    }

    public void validateFishWeatherTable() throws SQLException {
        String tableName = "fish_weather";
        String sqlCreate = """
                 CREATE TABLE '%s' (
                 'fish_id' INTEGER NOT NULL,
                 'weather_id' INTEGER NOT NULL,
                 FOREIGN KEY(fish_id) REFERENCES fish(id) ON DELETE CASCADE,
                 FOREIGN KEY(weather_id) REFERENCES weather(id) ON DELETE CASCADE
                 )
                 """.formatted(tableName);

        String sqlInsert = """
                INSERT INTO '%s' (fish_id, weather_id)
                 VALUES
                 (1, 1), (1, 2), (1, 3),
                 (2, 2), (2, 3),
                 (3, 1), (3, 3),
                 (4, 1), (4, 2), (4, 3),
                 (5, 1), (5, 2), (5, 3),
                 (6, 1), (6, 2), (6, 3),
                 (7, 2), (7, 3),
                 (8, 1), (8, 2), (8, 3),
                 (9, 1), (9, 2), (9, 3),
                 (10, 2), (10, 3),
                 (11, 1), (11, 3)
                """.formatted(tableName);
        validateTable(tableName, sqlCreate, sqlInsert);
    }

    private void validateTable(String tableName, String sqlCreate, String sqlInsert) throws SQLException {
        String sqlCheck = "SELECT COUNT(name) FROM sqlite_schema WHERE type='table' AND name='%s'".formatted(tableName);

        try (Connection conn = Main.getDataSource().createConnection();
             Statement cmd = conn.createStatement();
             ResultSet resultSet = cmd.executeQuery(sqlCheck))
        {
            int rows = resultSet.getInt(1);
            if (rows <= 0) {
                cmd.execute(sqlCreate);
                cmd.execute(sqlInsert);
            }
        }
    }
}
