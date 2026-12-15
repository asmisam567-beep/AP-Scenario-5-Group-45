package my.edu.taylors.ap.scenario.makerspace;

public record Member(String memberId, String name, boolean safetyQuizPassed) {

    public int numericId() {
        return Integer.parseInt(memberId.replaceAll("\\D", ""));
    }
}
