package my.edu.taylors.ap.scenario.makerspace;

import my.edu.taylors.ap.config.GroupProfile;

public record MakerspaceRules(int baseLoanHours, int maxActiveLoans, int lateFeeSenPerHour) {

    public static final int ODD_ID_BONUS_HOURS = 12;
    public static final int PRINTER_HOURS = 8;
    public static final int LATE_FEE_CAP_SEN = 3000;

    public static MakerspaceRules from(GroupProfile g) {
        return new MakerspaceRules(g.param("B"), g.param("C"), g.param("F"));
    }
}
