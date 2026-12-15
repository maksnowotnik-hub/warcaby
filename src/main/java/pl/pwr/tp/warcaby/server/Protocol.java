package pl.pwr.tp.warcaby.server;

import pl.pwr.tp.warcaby.model.Board;
import pl.pwr.tp.warcaby.model.Color;
import pl.pwr.tp.warcaby.model.Field;
import pl.pwr.tp.warcaby.model.Piece;
import pl.pwr.tp.warcaby.model.Position;

public class Protocol {
  public static final String WELCOME = "WELCOME";
  public static final String WAITING = "WAITING";
  public static final String MOVE = "MOVE";
  public static final String BOARD = "BOARD";
  public static final String YOUR_TURN = "YOUR_TURN";
  public static final String OPPONENT_TURN = "OPPONENT_TURN";
  public static final String INVALID = "INVALID";
  public static final String OPPONENT_LEFT = "OPPONENT_LEFT";

  private Protocol() {

  }

  public static String encodeBoard(Board board) {
    StringBuilder stringBuilder = new StringBuilder();
    for (int i = 7; i >= 0; i--) {
      for (int j = 0; j <= 7; j++) {
        Position position = new Position(j, i);
        Field field = board.getField(position);
        if (field.isEmpty()) {
          stringBuilder.append(".");
        } else {
          Piece piece = field.getPiece();
          if (piece.getColor() == Color.WHITE) {
            stringBuilder.append("w");
          } else {
            stringBuilder.append("b");
          }
        }
      }
    }
    return stringBuilder.toString();
  }
}