package net.academy.heartopia.tracker.dao;

import net.academy.heartopia.tracker.Main;
import net.academy.heartopia.tracker.enums.TimePeriod;
import net.academy.heartopia.tracker.enums.FishType;
import net.academy.heartopia.tracker.enums.Weather;
import net.academy.heartopia.tracker.model.Fish;

import java.sql.*;
import java.util.*;

// TODO that's a lot of repeated code, probably can move some stuff to sub-functions

public class FishDAO {

    public static List<Fish> getAll() throws SQLException {
        List<Fish> allFish = new ArrayList<>();

        String sql = """
                SELECT fish.id AS 'id', fish.name AS 'name', fish.level AS 'level',
                fish_type.title AS 'type', weather.title AS 'weather',
                time_period.title AS 'time', location.title AS 'location'
                FROM fish, fish_type, location
                LEFT JOIN fish_weather ON fish.id = fish_weather.fish_id
                LEFT JOIN weather ON weather.id = fish_weather.weather_id
                LEFT JOIN fish_time ON fish.id = fish_time.fish_id
                LEFT JOIN time_period ON time_period.id = fish_time.time_id
                WHERE fish.type_id = fish_type.id
                AND fish.location_id = location.id
                ORDER BY fish.id ASC
                """;

        long id;
        String name;
        int level;
        FishType type;
        Set<Weather> weather;
        Set<TimePeriod> time;
        String location;

        try (Connection conn = Main.getDataSource().createConnection();
             Statement cmd = conn.createStatement();
             ResultSet resultSet = cmd.executeQuery(sql);
        ) {
            // first obj
            resultSet.next();
            id = resultSet.getLong("id");
            name = resultSet.getString("name");
            level = resultSet.getInt("level");
            type = FishType.valueOf(resultSet.getString("type"));
            weather = new HashSet<>();
            weather.add(Weather.valueOf(resultSet.getString("weather")));
            time = new HashSet<>();
            time.add(TimePeriod.valueOf(resultSet.getString("time")));
            location = resultSet.getString("location");

            // all objects
            while (resultSet.next()) {
                long nextId = resultSet.getLong("id");

                if (nextId == id) {
                    weather.add(Weather.valueOf(resultSet.getString("weather")));
                    time.add(TimePeriod.valueOf(resultSet.getString("time")));
                }
                else {
                    Fish fish = Fish.builder()
                            .withID(id)
                            .withName(name)
                            .withLevel(level)
                            .withType(type)
                            .withWeather(weather)
                            .withTimePeriod(time)
                            .withLocation(location)
                            .build();
                    allFish.add(fish);

                    id = nextId;
                    name = resultSet.getString("name");
                    level = resultSet.getInt("level");
                    type = FishType.valueOf(resultSet.getString("type"));
                    weather = new HashSet<>();
                    weather.add(Weather.valueOf(resultSet.getString("weather")));
                    time = new HashSet<>();
                    time.add(TimePeriod.valueOf(resultSet.getString("time")));
                    location = resultSet.getString("location");
                }
            }

            // last obj
            Fish fish = Fish.builder()
                    .withID(id)
                    .withName(name)
                    .withLevel(level)
                    .withType(type)
                    .withWeather(weather)
                    .withTimePeriod(time)
                    .withLocation(location)
                    .build();
            allFish.add(fish);
        }
        return Collections.unmodifiableList(allFish);
    }

    public static List<Fish> getAvailable() throws SQLException {
        List<Fish> availableFish = new ArrayList<>();

        // TODO do datetime check in sql instead later
        String sql = """
                SELECT fish.id AS 'id', fish.name AS 'name', fish.level AS 'level',
                fish_type.title AS 'type', weather.title AS 'weather',
                time_period.title AS 'time', location.title AS 'location'
                FROM fish, fish_type, location
                LEFT JOIN fish_weather ON fish.id = fish_weather.fish_id
                LEFT JOIN weather ON weather.id = fish_weather.weather_id
                LEFT JOIN fish_time ON fish.id = fish_time.fish_id
                LEFT JOIN time_period ON time_period.id = fish_time.time_id
                WHERE fish.type_id = fish_type.id
                AND fish.location_id = location.id
                AND time_period.title = ?
                ORDER BY fish.id ASC
                """;

        long id;
        String name;
        int level;
        FishType type;
        Set<Weather> weather;
        Set<TimePeriod> time;
        String location;

        try (Connection conn = Main.getDataSource().createConnection();
             PreparedStatement cmd = conn.prepareStatement(sql)
        ) {
            cmd.setString(1, Main.getCurTimePeriod().toString());
            try (ResultSet resultSet = cmd.executeQuery()) {
                // first obj
                resultSet.next();
                id = resultSet.getLong("id");
                name = resultSet.getString("name");
                level = resultSet.getInt("level");
                type = FishType.valueOf(resultSet.getString("type"));
                weather = new HashSet<>();
                weather.add(Weather.valueOf(resultSet.getString("weather")));
                time = new HashSet<>();
                time.add(TimePeriod.valueOf(resultSet.getString("time")));
                location = resultSet.getString("location");

                // all objects
                while (resultSet.next()) {
                    long nextId = resultSet.getLong("id");

                    if (nextId == id) {
                        weather.add(Weather.valueOf(resultSet.getString("weather")));
                        time.add(TimePeriod.valueOf(resultSet.getString("time")));
                    }
                    else {
                        Fish fish = Fish.builder()
                                .withID(id)
                                .withName(name)
                                .withLevel(level)
                                .withType(type)
                                .withWeather(weather)
                                .withTimePeriod(time)
                                .withLocation(location)
                                .build();
                        availableFish.add(fish);

                        id = nextId;
                        name = resultSet.getString("name");
                        level = resultSet.getInt("level");
                        type = FishType.valueOf(resultSet.getString("type"));
                        weather = new HashSet<>();
                        weather.add(Weather.valueOf(resultSet.getString("weather")));
                        time = new HashSet<>();
                        time.add(TimePeriod.valueOf(resultSet.getString("time")));
                        location = resultSet.getString("location");
                    }
                }

                // last obj
                Fish fish = Fish.builder()
                        .withID(id)
                        .withName(name)
                        .withLevel(level)
                        .withType(type)
                        .withWeather(weather)
                        .withTimePeriod(time)
                        .withLocation(location)
                        .build();
                availableFish.add(fish);
            }
        }
        return Collections.unmodifiableList(availableFish);
    }

    public static Fish getByID(long id) throws SQLException {
        String sql = """
                SELECT fish.id AS 'id', fish.name AS 'name', fish.level AS 'level',
                fish_type.title AS 'type', weather.title AS 'weather',
                time_period.title AS 'time', location.title AS 'location'
                FROM fish, fish_type, location
                LEFT JOIN fish_weather ON fish.id = fish_weather.fish_id
                LEFT JOIN weather ON weather.id = fish_weather.weather_id
                LEFT JOIN fish_time ON fish.id = fish_time.fish_id
                LEFT JOIN time_period ON time_period.id = fish_time.time_id
                WHERE fish.type_id = fish_type.id
                AND fish.location_id = location.id
                AND fish.id = ?
                """;

        String name;
        int level;
        FishType type;
        Set<Weather> weather;
        Set<TimePeriod> time;
        String location;

        try (Connection conn = Main.getDataSource().createConnection();
             PreparedStatement cmd = conn.prepareStatement(sql)
        ) {
            cmd.setLong(1, id);

            try (ResultSet resultSet = cmd.executeQuery()) {
                if (!resultSet.next())
                    throw new ArrayIndexOutOfBoundsException("Object with id %d does not exists".formatted(id));

                // first obj
                resultSet.next();
                name = resultSet.getString("name");
                level = resultSet.getInt("level");
                type = FishType.valueOf(resultSet.getString("type"));
                weather = new HashSet<>();
                weather.add(Weather.valueOf(resultSet.getString("weather")));
                time = new HashSet<>();
                time.add(TimePeriod.valueOf(resultSet.getString("time")));
                location = resultSet.getString("location");

                // all objects
                while (resultSet.next()) {
                    weather.add(Weather.valueOf(resultSet.getString("weather")));
                    time.add(TimePeriod.valueOf(resultSet.getString("time")));
                }

                return Fish.builder()
                        .withID(id)
                        .withName(name)
                        .withLevel(level)
                        .withType(type)
                        .withWeather(weather)
                        .withTimePeriod(time)
                        .withLocation(location)
                        .build();
            }
        }
    }

    // tmp for console
    public static long getIdByName(String name) throws SQLException {
        String sql = "SELECT id FROM fish WHERE fish.name = ?";

        try (Connection conn = Main.getDataSource().createConnection();
             PreparedStatement cmd = conn.prepareStatement(sql)
        ) {
            cmd.setString(1, name);

            try (ResultSet resultSet = cmd.executeQuery()) {
                if (!resultSet.next())
                    throw new ArrayIndexOutOfBoundsException("Fish with name %s does not exists".formatted(name));
                return resultSet.getLong("id");
            }
        }
    }

    public static long getID(Fish fish) throws SQLException {
        String sql = """
                SELECT id FROM fish WHERE name = ?
                """;

        try (Connection conn = Main.getDataSource().createConnection();
             PreparedStatement cmd = conn.prepareStatement(sql)) {
            cmd.setString(1, fish.name());

            try (ResultSet rs = cmd.executeQuery()) {
                rs.next();
                return rs.getLong("id");
            }
        }
    }

    public static void add(Fish fish) throws SQLException {
        long fish_id;
        String sqlFish = """
                INSERT INTO fish (name, level, is_caught, type_id, location_id)
                VALUES
                (?, ?, ?,
                (SELECT id FROM fish_type WHERE title = ?),
                (SELECT id FROM location WHERE title = ?))
                """;

        // TODO it doesn't want to bulk insert?? investigate wth
//        StringBuilder sqlTime = new StringBuilder("INSERT INTO fish_time (fish_id, time_id) VALUES ");
//        sqlTime.append("(?, ?), ".repeat(fish.timePeriod().size() - 1));
//        sqlTime.append("(?, ?)");

//        StringBuilder sqlWeather = new StringBuilder("INSERT INTO fish_weather (fish_id, weather_id) VALUES ");
//        sqlTime.append("(?, ?), ".repeat(fish.weather().size() - 1));
//        sqlTime.append("(?, ?)");

        String sqlTime = "INSERT INTO fish_time(fish_id, time_id) VALUES (?,?)";
        String sqlWeather = "INSERT INTO fish_weather (fish_id, weather_id) VALUES (?,?)";

        try (Connection conn = Main.getDataSource().createConnection()) {
            try (PreparedStatement cmd = conn.prepareStatement(sqlFish)) {
                cmd.setString(1, fish.name());
                cmd.setInt(2, fish.level());
                cmd.setBoolean(3, fish.isCaught());
                cmd.setString(4, fish.type().toString());
                cmd.setString(5, fish.location());
                cmd.execute();
            }

            fish_id = getID(fish);

            try (PreparedStatement cmd = conn.prepareStatement(sqlTime)) {
                for (TimePeriod timePeriod : fish.timePeriod()) {
                    cmd.setLong(1, fish_id);
                    cmd.setInt(2, timePeriod.getID());
                    cmd.execute();
                }
            }

            try (PreparedStatement cmd = conn.prepareStatement(sqlWeather)) {
                for (Weather weather : fish.weather()) {
                    cmd.setLong(1, fish_id);
                    cmd.setInt(2, weather.getID());
                    cmd.execute();
                }
            }
//            try (PreparedStatement cmd = conn.prepareStatement(String.valueOf(sqlWeather))) {
//                int count = 1;
//
//                for (Weather weather : fish.weather()) {
//                    cmd.setLong(count++, fish_id);
//                    cmd.setInt(count++, weather.getID());
//                }
//                cmd.execute();
//            }
        }
    }

    public static void update(long id, Fish fish) throws SQLException {
        String sql = """
                UPDATE fish
                SET name = ?,
                level = ?,
                type_id = (SELECT id FROM fish_type WHERE title = ?),
                location_id = (SELECT id FROM location WHERE title = ?),
                is_caught = ?
                WHERE id = ?
                """;

        try (Connection conn = Main.getDataSource().createConnection();
             PreparedStatement cmd = conn.prepareStatement(sql)) {
            cmd.setString(1, fish.name());
            cmd.setInt(2, fish.level());
            cmd.setString(3, fish.type().toString());
            cmd.setString(4, fish.location());
            cmd.setBoolean(5, fish.isCaught());
            cmd.setLong(6, id);

            cmd.execute();
        }
    }

    public static void delete(long id) throws SQLException {
        String sql = "DELETE FROM fish WHERE id = ?";

        try (Connection conn = Main.getDataSource().createConnection();
             PreparedStatement cmd = conn.prepareStatement(sql)) {
            cmd.setLong(1, id);

            cmd.execute();
        }
    }
}
