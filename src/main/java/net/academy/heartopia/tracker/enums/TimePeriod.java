package net.academy.heartopia.tracker.enums;

public enum TimePeriod {
    Night(1),
    Morning(2),
    Day(3),
    Evening(4);

    private final int id;

    TimePeriod(int id) {
        this.id = id;
    }

    public int getID() {
        return id;
    }
}
