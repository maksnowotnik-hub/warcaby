package pl.pwr.tp.warcaby.model;

/** captured wskazuje pole zbitego piona lub ma wartość null przy braku bicia. */
public record MoveResult(boolean valid, String reason, Position captured) {
  public static MoveResult rejected(String reason) {
    return new MoveResult(false, reason, null);
  }

  public static MoveResult accepted(Position captured) {
    return new MoveResult(true, "", captured);
  }
}
