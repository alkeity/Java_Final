package net.academy.heartopia.tracker.model;

import net.academy.heartopia.tracker.enums.DayTime;
import net.academy.heartopia.tracker.enums.FishType;
import net.academy.heartopia.tracker.enums.Weather;

import java.util.List;

public record Fish(
        long id,
        String name,
        int level,
        FishType type,
        List<Weather> weather,
        List<DayTime> dayTime,
        String location
) {}
