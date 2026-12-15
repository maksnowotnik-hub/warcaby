package pl.pwr.tp.warcaby.model;

import java.util.Objects;

/** Jedna rozgrywka współdzielona przez dwa wątki graczy na serwerze. */
public class Game {
  private final Board board = new Board();
  private final MoveValidator validator;
  private Color currentTurn = Color.WHITE;

  public Game() {
    this(new BasicMoveValidator());
  }

  public Game(MoveValidator validator) {
    this.validator = Objects.requireNonNull(validator);
  }

  /** Sprawdzenie i wykonanie ruchu odbywa się pod jedną blokadą. */
  public synchronized MoveResult makeMove(Color who, Move move) {
    if (who != currentTurn) {
      return MoveResult.rejected("Teraz ruch przeciwnika");
    }
    if (move == null) {
      return MoveResult.rejected("Brak ruchu");
    }
    MoveResult result = validator.validate(board, who, move);
    if (!result.valid()) {
      return result;
    }

    board.movePiece(move.from(), move.to());
    if (result.captured() != null) {
      board.removePiece(result.captured());
    }
    currentTurn = currentTurn.opposite();
    return result;
  }

  public synchronized Color getCurrentTurn() {
    return currentTurn;
  }

  /** Serwer otrzymuje stabilną kopię planszy do wysłania graczom. */
  public synchronized Board getBoard() {
    return new Board(board);
  }
}
