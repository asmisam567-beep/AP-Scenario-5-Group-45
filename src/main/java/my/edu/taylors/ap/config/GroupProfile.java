package my.edu.taylors.ap.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record GroupProfile(int groupNumber, Scenario scenario, Map<String, Integer> params, String token) {

    public GroupProfile {
        params = Collections.unmodifiableMap(new LinkedHashMap<>(params));
    }

    public String groupCode() {
        return String.format("G%02d", groupNumber);
    }

    public String watermarkId() {
        return "ITS66704-" + groupCode() + "-" + token;
    }

    public int param(String key) {
        Integer v = params.get(key);
        if (v == null) {
            throw new IllegalArgumentException("Parameter '" + key + "' is not defined for " + scenario);
        }
        return v;
    }
}
