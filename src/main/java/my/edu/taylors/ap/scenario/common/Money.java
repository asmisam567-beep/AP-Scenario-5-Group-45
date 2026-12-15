package my.edu.taylors.ap.scenario.common;

public final class Money {

    private Money() { }

    public static String rm(long sen) {
        String sign = sen < 0 ? "-" : "";
        long abs = Math.abs(sen);
        return String.format("%sRM%d.%02d", sign, abs / 100, abs % 100);
    }

    public static long percentOf(long sen, int percent) {
        return Math.floorDiv(sen * percent + 50, 100);
    }

    public static long roundToNearest5Sen(long sen) {
        long r = Math.floorMod(sen, 5);
        return r <= 2 ? sen - r : sen + (5 - r);
    }
}
