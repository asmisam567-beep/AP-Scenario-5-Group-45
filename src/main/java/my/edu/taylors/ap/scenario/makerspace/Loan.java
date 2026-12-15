package my.edu.taylors.ap.scenario.makerspace;

public record Loan(String loanId, String memberId, String equipmentCode, String start, String due, String returnedAt) {

    public boolean active() {
        return returnedAt == null || returnedAt.isBlank();
    }

    public Loan returned(String when) {
        return new Loan(loanId, memberId, equipmentCode, start, due, when);
    }
}
