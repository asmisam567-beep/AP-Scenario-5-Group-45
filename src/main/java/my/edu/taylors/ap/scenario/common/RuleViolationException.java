package my.edu.taylors.ap.scenario.common;

public class RuleViolationException extends Exception {

    private final String ruleId;

    public RuleViolationException(String ruleId, String message) {
        super(ruleId + ": " + message);
        this.ruleId = ruleId;
    }

    public String ruleId() {
        return ruleId;
    }
}
