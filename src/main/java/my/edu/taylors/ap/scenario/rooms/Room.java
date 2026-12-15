package my.edu.taylors.ap.scenario.rooms;

public record Room(String code, String type, int capacity, boolean projector) {

    public boolean endsInOddDigit() {
        char last = code.charAt(code.length() - 1);
        return Character.isDigit(last) && (last - '0') % 2 == 1;
    }
}
