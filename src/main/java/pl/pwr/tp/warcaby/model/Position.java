package pl.pwr.tp.warcaby.model;

/** Obie współrzędne liczymy od zera. A1 to (0, 0), H8 to (7, 7). */
public record Position(int col, int row) {
  /** Pozycja zawsze musi należeć do planszy. */
  public Position {
    if (col < 0 || col >= Board.SIZE || row < 0 || row >= Board.SIZE) {
      throw new IllegalArgumentException("Pozycja poza planszą");
    }
  }

  /** Zamienia zapis gracza na indeksy tablicy. */
  public static Position parse(String text) {
    if (text == null || !text.matches("[a-hA-H][1-8]")) {
      throw new IllegalArgumentException("Podaj pole od A1 do H8");
    }
    return new Position(Character.toUpperCase(text.charAt(0)) - 'A', text.charAt(1) - '1');
  }

  public boolean isDark() {
    return (col + row) % 2 == 0;
  }

  @Override
  public String toString() {
    return "" + (char) ('A' + col) + (row + 1);
  }
}
