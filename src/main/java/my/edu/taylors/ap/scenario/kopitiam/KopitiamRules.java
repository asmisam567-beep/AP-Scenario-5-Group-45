package my.edu.taylors.ap.scenario.kopitiam;

import my.edu.taylors.ap.config.GroupProfile;

public record KopitiamRules(int freeToastThresholdSen, int rushHourTehTarikCap, int rushHourEndMinute, int serviceChargePercent) {

    public static final String TEH_TARIK = "D01";
    public static final String KAYA_TOAST = "K01";
    public static final int CONTAINER_FEE_SEN = 20;
    public static final int TREAT_START_MINUTE = 15 * 60;      
    public static final int TREAT_END_MINUTE = 18 * 60;        

    public static KopitiamRules from(GroupProfile g) {
        return new KopitiamRules(g.param("T"), g.param("N"), g.param("H"), g.param("S"));
    }
}
