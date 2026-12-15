package my.edu.taylors.ap.scenario.rooms;

import my.edu.taylors.ap.config.GroupProfile;

import java.time.DayOfWeek;

public record RoomRules(DayOfWeek blockedDay, int maxHours, int capacityPercent, int minAdvanceHours) {

    public static final int OPEN_MINUTE = 8 * 60;
    public static final int CLOSE_MINUTE = 22 * 60;

    public static RoomRules from(GroupProfile g) {
        return new RoomRules(DayOfWeek.of(g.param("W")), g.param("L"), g.param("P"), g.param("A"));
    }

    public int maxGroup(int capacity) {
        return capacity * capacityPercent / 100;
    }
}
