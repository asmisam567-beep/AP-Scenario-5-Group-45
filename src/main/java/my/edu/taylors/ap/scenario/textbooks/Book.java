package my.edu.taylors.ap.scenario.textbooks;

public record Book(String isbn, String title, int edition, int year, int listPriceSen, String supersededBy) {

    public boolean superseded() {
        return supersededBy != null && !supersededBy.isBlank();
    }
}
