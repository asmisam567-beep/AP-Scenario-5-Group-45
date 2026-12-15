package my.edu.taylors.ap.scenario.common;

import java.util.concurrent.Callable;

public record StructuredResult(String summary, Callable<String> commit) {

    public static StructuredResult infoOnly(String summary) {
        return new StructuredResult(summary, null);
    }

    public boolean committable() {
        return commit != null;
    }
}
