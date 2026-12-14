package pl.pwr.tp.warcaby.model;

/** Kolor gracza i jego pionów. */
public enum Color {
  WHITE, BLACK;

  public Color opposite() {
    return this == WHITE ? BLACK : WHITE;
  }
}
