package pl.pwr.tp.warcaby.model;

/** Zasady pierwszej iteracji. Bicie jest pojedyncze i dobrowolne. */
public class BasicMoveValidator implements MoveValidator {
  @Override
  public MoveResult validate(Board board, Color who, Move move) {
    Position from = move.from();
    Position to = move.to();
    if (!from.isDark() || !to.isDark()) {
      return MoveResult.rejected("Gra odbywa się tylko na ciemnych polach");
    }
    Field start = board.getField(from);
    if (start.isEmpty()) {
      return MoveResult.rejected("Pole początkowe jest puste");
    }
    if (start.getPiece().getColor() != who) {
      return MoveResult.rejected("To pion przeciwnika");
    }
    if (!board.getField(to).isEmpty()) {
      return MoveResult.rejected("Pole docelowe jest zajęte");
    }

    int dx = to.col() - from.col();
    int dy = to.row() - from.row();
    int forward = who == Color.WHITE ? 1 : -1;
    if (Math.abs(dx) == 1 && dy == forward) {
      return MoveResult.accepted(null);
    }
    if (Math.abs(dx) == 2 && Math.abs(dy) == 2) {
      Position middle = new Position(from.col() + dx / 2, from.row() + dy / 2);
      Piece jumped = board.getField(middle).getPiece();
      if (jumped != null && jumped.getColor() == who.opposite()) {
        return MoveResult.accepted(middle);
      }
      return MoveResult.rejected("Można przeskoczyć tylko pion przeciwnika");
    }
    return MoveResult.rejected("Niedozwolony kierunek lub długość ruchu");
  }
}
