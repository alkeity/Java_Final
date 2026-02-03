package net.academy.heartopia.tracker;

import net.academy.heartopia.tracker.dao.TimePeriodDAO;
import net.academy.heartopia.tracker.dao.FishDAO;
import net.academy.heartopia.tracker.db.TableValidator;
import net.academy.heartopia.tracker.db.DataSource;
import net.academy.heartopia.tracker.enums.TimePeriod;
import net.academy.heartopia.tracker.model.Fish;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;

public class Main {
    private static TimePeriod curTimePeriod;
    private static HashMap<TimePeriod, List<Integer>> timeConstraints;
    private static DataSource dataSource;

    static void main() {
        init();
        try {
            List<Fish> fish = FishDAO.getAll();
            fish.forEach(System.out::println);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static void init() {
        dataSource = new DataSource();

        TableValidator tb = new TableValidator();
        try {
            tb.validateTables();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        try {
            timeConstraints = TimePeriodDAO.getTimeConstraints();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        curTimePeriod = TimePeriodDAO.getCurrentDayTime();

    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static HashMap<TimePeriod, List<Integer>> getTimeConstraints() {
        return timeConstraints;
    }

    public static TimePeriod getCurTimePeriod() {
        return curTimePeriod;
    }
}
