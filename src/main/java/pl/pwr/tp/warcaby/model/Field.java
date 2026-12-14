package pl.pwr.tp.warcaby.model;

import java.util.Objects;

/** Pole planszy. Wartość null oznacza brak pionka. */
public class Field {
  private final Position position;
  private Piece piece;

  public Field(Position position) {
    this.position = Objects.requireNonNull(position);
  }

  public Position getPosition() {
    return position;
  }

  public boolean isEmpty() {
    return piece == null;
  }

  public Piece getPiece() {
    return piece;
  }

  public void setPiece(Piece piece) {
    this.piece = piece;
  }
}
