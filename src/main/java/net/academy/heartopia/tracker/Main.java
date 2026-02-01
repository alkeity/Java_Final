package net.academy.heartopia.tracker;

import net.academy.heartopia.tracker.db.TableValidator;
import net.academy.heartopia.tracker.db.DataSource;

import java.sql.SQLException;

public class Main {
    private static DataSource dataSource;

    static void main() {
        init();
    }

    private static void init() {
        dataSource = new DataSource();

        TableValidator tb = new TableValidator();
        try {
            tb.validateTables();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static DataSource getDataSource() {
        return dataSource;
    }
}
