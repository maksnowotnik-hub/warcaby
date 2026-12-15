package pl.pwr.tp.warcaby.model;

import java.util.Objects;

/** Niezmienny pion gracza. */
public final class Piece {
  private final Color color;

  public Piece(Color color) {
    this.color = Objects.requireNonNull(color);
  }

  public Color getColor() {
    return color;
  }
}
