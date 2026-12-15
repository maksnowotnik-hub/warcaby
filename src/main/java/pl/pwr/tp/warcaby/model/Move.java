package pl.pwr.tp.warcaby.model;

import java.util.Objects;

/** Ruch z pola początkowego na końcowe. */
public record Move(Position from, Position to) {
  public Move {
    Objects.requireNonNull(from);
    Objects.requireNonNull(to);
  }

  /** Sprawdza format. Legalność ruchu zależy od stanu gry. */
  public static Move parse(String text) {
    if (text == null || text.length() != 5 || text.charAt(2) != '-') {
      throw new IllegalArgumentException("Podaj ruch w formacie A3-B4");
    }
    return new Move(Position.parse(text.substring(0, 2)), Position.parse(text.substring(3)));
  }

  @Override
  public String toString() {
    return from + "-" + to;
  }
}
