package net.academy.heartopia.tracker;

import net.academy.heartopia.tracker.dao.TimePeriodDAO;
import net.academy.heartopia.tracker.dao.FishDAO;
import net.academy.heartopia.tracker.db.TableValidator;
import net.academy.heartopia.tracker.db.DataSource;
import net.academy.heartopia.tracker.enums.FishType;
import net.academy.heartopia.tracker.enums.TimePeriod;
import net.academy.heartopia.tracker.enums.Weather;
import net.academy.heartopia.tracker.model.Fish;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    private static TimePeriod curTimePeriod;
    private static HashMap<TimePeriod, List<Integer>> timeConstraints;
    private static DataSource dataSource;

    static void main() {
        if (!init()) return;

        int choice = -1;

        showOptions();

        try (Scanner scanner = new Scanner(System.in)) {
            while (choice != 0) {
                choice = getInputInt(
                        scanner,
                        "Enter your choice (6 to show options): ",
                        "Incorrect input, please enter digits from 0 to 6.");

                switch (choice) {
                    case 1: {
                        showAvailableFish();
                        break;
                    }
                    case 2: {
                        showAllFish();
                        break;
                    }
                    case 3: {
                        addFish(scanner);
                        break;
                    }
                    case 4: {
                        updateFish(scanner);
                        break;
                    }
                    case 5: {
                        deleteFish(scanner);
                        break;
                    }
                    case 6: {
                        showOptions();
                        break;
                    }
                    case 0: break;
                    default: break;
                }
            }
        }


    }

    private static void showOptions() {
        System.out.println("""
                    Options:
                    1. Show currently available fish;
                    2. Show all fish;
                    3. Add new fish;
                    4. Update existing fish;
                    5. Delete existing fish;
                    6. Show options;
                    0. Quit
                    """);
    }

    private static boolean init() {
        dataSource = new DataSource();

        TableValidator tb = new TableValidator();
        try {
            tb.validateTables();
        } catch (SQLException e) {
            System.out.println("Couldn't validate database, app could not start.");
            return false;
        }

        try {
            timeConstraints = TimePeriodDAO.getTimeConstraints();
        } catch (SQLException e) {
            System.out.println("Couldn't get time period constraints from db, app could not start.");
            return false;
        }

        curTimePeriod = TimePeriodDAO.getCurrentDayTime();
        return true;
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

    // console tmps

    private static void showAvailableFish() {
        try {
            System.out.printf("Current time period: %s (%d:00 - %d:00)%n",
                    curTimePeriod,
                    timeConstraints.get(curTimePeriod).getFirst(),
                    timeConstraints.get(curTimePeriod).getLast());
            System.out.println("Available fish:");
            List<Fish> availableFish = FishDAO.getAvailable()
                    .stream().sorted(Comparator.comparingInt(Fish::level)).toList();

            availableFish.forEach(f -> {
                System.out.printf("lv.%d %s, %s fish at %s; required weather: %s\n",
                        f.level(), f.name(), f.type(), f.location(), f.weather());
            });
        } catch (SQLException e) {
            System.out.println("Something went wrong:");
            e.printStackTrace();
        }
    }

    private static void showAllFish() {
        try {
            System.out.println("All fish:");
            List<Fish> availableFish = FishDAO.getAll()
                    .stream().sorted(Comparator.comparingInt(Fish::level)).toList();

            availableFish.forEach(System.out::print);
        } catch (SQLException e) {
            System.out.println("Something went wrong:");
            e.printStackTrace();
        }
    }

    private static void addFish(Scanner scanner) {
        boolean isValid = false;

        System.out.println("Enter required data:");
        String name = getInputString(scanner,
                "Fish name:",
                "Incorrect input.");

        int level = getInputInt(scanner,
                "Fish level:",
                "Incorrect input, please use numbers.");

        FishType type = FishType.River;
        while (!isValid) {
            String typeStr = getInputString(scanner,
                    "Fish type:\n(Enter River, Lake or Sea)",
                    "Incorrect input, please use numbers.");
            try {
                type = FishType.valueOf(typeStr);
                isValid = true;
            } catch (IllegalArgumentException e) {
                System.out.println("Couldn't convert to enum, please enter data correctly.");
            }
        }
        isValid = false;

        Set<Weather> weather = Set.of(Weather.Sunny);
        while (!isValid) {
            String weatherStr = getInputString(scanner,
                    "Enter required weather, separated by spaces (ex: Sunny Rain Rainbow)",
                    "Incorrect input");
            try {
                weather = Stream.of(weatherStr.split(" "))
                        .map(Weather::valueOf)
                        .collect(Collectors.toSet());
                isValid = true;
            } catch (IllegalArgumentException e) {
                System.out.println("Couldn't convert to enum, please enter data correctly.");
            }
        }
        isValid = false;

        Set<TimePeriod> timePeriod = Set.of(TimePeriod.Day);
        while (!isValid) {
            String timePeriodStr = getInputString(scanner,
                    "Enter required time, separated by spaces (ex: Night Morning Day Evening)",
                    "Incorrect input");
            try {
                timePeriod = Stream.of(timePeriodStr.split(" "))
                        .map(TimePeriod::valueOf)
                        .collect(Collectors.toSet());
                isValid = true;
            } catch (IllegalArgumentException e) {
                System.out.println("Couldn't convert to enum, please enter data correctly.");
            }
        }

        String location = getInputString(scanner,
                "Enter location:",
                "Incorrect input.");

        Fish newFish = Fish.builder()
                            .withID(0)
                            .withName(name)
                            .withLevel(level)
                            .withType(type)
                            .withWeather(weather)
                            .withTimePeriod(timePeriod)
                            .withLocation(location)
                            .build();

        try {
            FishDAO.add(newFish);
            System.out.println("Creation successful!");
        } catch (SQLException e) {
            System.out.printf("Something went wrong while adding new fish:");
            System.out.println(e.getMessage());
        }
    }

    private static void updateFish(Scanner scanner) {
        String name = getInputString(scanner,
                "Enter name of fish you want to update:",
                "Incorrect input.");

        long id;
        try {
            id = FishDAO.getIdByName(name);
        } catch (SQLException | ArrayIndexOutOfBoundsException e)
        {
            System.out.printf("No fish with name %s found.", name);
            return;
        }

        Fish fish;
        try {
            fish = FishDAO.getByID(id);
        } catch (SQLException e) {
            System.out.println("Something went wrong:");
            e.printStackTrace();
            return;
        }

        System.out.println("Fish you want to edit:");
        System.out.println(fish);

        System.out.println(
                "Enter new data:\n(if you want to keep same values, please enter them just like in the data)"
        );
        boolean isValid = false;

        String newName = getInputString(scanner,
                "Fish name:",
                "Incorrect input.");

        int level = getInputInt(scanner,
                "Fish level:",
                "Incorrect input, please use numbers.");

        FishType type = FishType.River;
        while (!isValid) {
            String typeStr = getInputString(scanner,
                    "Fish type:\n(Enter River, Lake or Sea)",
                    "Incorrect input, please use numbers.");
            try {
                type = FishType.valueOf(typeStr);
                isValid = true;
            } catch (IllegalArgumentException e) {
                System.out.println("Couldn't convert to enum, please enter data correctly.");
            }
        }
        isValid = false;

        String location = getInputString(scanner,
                "Enter location:",
                "Incorrect input.");

        Fish updFish = Fish.builder()
                .withID(id)
                .withName(newName)
                .withLevel(level)
                .withType(type)
                .withWeather(fish.weather())
                .withTimePeriod(fish.timePeriod())
                .withLocation(location)
                .build();

        try {
            FishDAO.update(id, updFish);
            System.out.println("Update successful!");
        } catch (SQLException e) {
            System.out.println("Something went wrong while updating fish:");
            System.out.println(e.getMessage());

        }
    }

    private static void deleteFish(Scanner scanner) {
        String fishName = getInputString(scanner,
                "Enter name of fish you want to remove:",
                "Incorrect input.");

        long id;
        try {
            id = FishDAO.getIdByName(fishName);
            FishDAO.delete(id);
            System.out.printf("Deletion of %s successful.\n", fishName);
        } catch (SQLException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Something went wrong:");
            System.out.println(e.getMessage());
        }
    }

    private static int getInputInt(Scanner scanner, String label, String errorMsg) {
        boolean isValid = false;
        int result = 0;
        System.out.println(label);
        while (!isValid) {
            try {
                result = scanner.nextInt();
                isValid = true;
            }
            catch (InputMismatchException exc) {
                System.out.println(errorMsg);
                scanner.nextLine();
            }
        }
        scanner.nextLine();
        return result;
    }

    private static String getInputString(Scanner scanner, String label, String errorMsg) {
        boolean isValid = false;
        String result = "";
        System.out.println(label);
        while (!isValid) {
            try {
                result = scanner.nextLine();
                isValid = true;
            }
            catch (InputMismatchException exc) {
                System.out.println(errorMsg);
                scanner.nextLine();
            }
        }
        return result;
    }
}
