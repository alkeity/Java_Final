package net.academy.heartopia.tracker.model;

import net.academy.heartopia.tracker.enums.TimePeriod;
import net.academy.heartopia.tracker.enums.FishType;
import net.academy.heartopia.tracker.enums.Weather;

import java.util.Set;

public record Fish(
        long id,
        String name,
        int level,
        FishType type,
        Set<Weather> weather,
        Set<TimePeriod> timePeriod,
        String location,
        boolean isCaught
) {
    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String toString() {
        return "lv.%d %s, %s fish at %s; required time: %s; required weather: %s\n"
                .formatted(level, name, type, location, timePeriod, weather);
    }

    public static class Builder {
        private long id;
        private String name;
        private int level;
        private FishType type;
        private Set<Weather> weather;
        private Set<TimePeriod> timePeriod;
        private String location;
        private boolean isCaught;

        private Builder() {}

        public Builder withID(long id) {
            this.id = id;
            return this;
        }

        public Builder withName(String name) {
            this.name = name;
            return this;
        }

        public Builder withLevel(int level) {
            this.level = level;
            return this;
        }

        public Builder withType(FishType type) {
            this.type = type;
            return this;
        }

        public Builder withWeather(Set<Weather> weather) {
            this.weather = weather;
            return this;
        }

        public Builder withTimePeriod(Set<TimePeriod> timePeriod) {
            this.timePeriod = timePeriod;
            return this;
        }

        public Builder withLocation(String location) {
            this.location = location;
            return this;
        }

        public Fish build() {
            return new Fish(id, name, level, type, weather, timePeriod, location, isCaught);
        }
    }
}
