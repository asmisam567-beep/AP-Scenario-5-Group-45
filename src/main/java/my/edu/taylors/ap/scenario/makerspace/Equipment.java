package my.edu.taylors.ap.scenario.makerspace;

public record Equipment(String code, String name, String category, int quantity) {

    public boolean needsSafetyQuiz() {
        return "SOLDERING".equals(category) || "LASER".equals(category);
    }
}
