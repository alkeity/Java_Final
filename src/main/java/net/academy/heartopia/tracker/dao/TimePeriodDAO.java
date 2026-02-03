package net.academy.heartopia.tracker.dao;

import net.academy.heartopia.tracker.Main;
import net.academy.heartopia.tracker.enums.TimePeriod;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;

public class TimePeriodDAO {

    public static HashMap<TimePeriod, List<Integer>> getTimeConstraints() throws SQLException {
        HashMap<TimePeriod, List<Integer>> constraints = new HashMap<>();

        String sql = """
                SELECT title, start, end
                FROM time_period
                """;

        String name;
        int start, end;

        try (Connection conn = Main.getDataSource().createConnection();
             Statement cmd = conn.createStatement();
             ResultSet rs = cmd.executeQuery(sql)) {
            while (rs.next()) {
                name = rs.getString("title");
                start = rs.getInt("start");
                end = rs.getInt("end");

                constraints.put(TimePeriod.valueOf(name), List.of(start, end));
            }
        }

        return constraints;
    }

    public static TimePeriod getCurrentDayTime() {
        int hour = LocalTime.now().getHour();
        HashMap<TimePeriod, List<Integer>> constraints = Main.getTimeConstraints();

        for (TimePeriod key : constraints.keySet()) {
            if (hour >= constraints.get(key).getFirst() && hour < constraints.get(key).getLast())
                return key;
        }
        return TimePeriod.Evening; // костыль
    }
}
