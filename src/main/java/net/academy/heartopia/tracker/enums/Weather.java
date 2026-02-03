package net.academy.heartopia.tracker.enums;

public enum Weather {
    Sunny(1),
    Rain(2),
    Rainbow(3);

    private final int id;

    Weather(int id) {
        this.id = id;
    }

    public int getID() {
        return id;
    }
}
