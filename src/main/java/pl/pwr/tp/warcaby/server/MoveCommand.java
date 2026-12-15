package pl.pwr.tp.warcaby.server;

import pl.pwr.tp.warcaby.model.Game;
import pl.pwr.tp.warcaby.model.Move;
import pl.pwr.tp.warcaby.model.MoveResult;

public class MoveCommand implements Command {
  private Move move;

  public MoveCommand(Move move) {
    this.move = move;
  }

  @Override
  public void execute(Game game, PlayerHandler sender) {
    MoveResult moveResult = game.makeMove(sender.getColor(), move);
    String board = Protocol.encodeBoard(game.getBoard());
    if (moveResult.valid()) {
      sender.send(Protocol.BOARD + " " + board);
      sender.send(Protocol.OPPONENT_TURN);

      sender.getOpponent().send(Protocol.BOARD + " " + board);
      sender.getOpponent().send(Protocol.YOUR_TURN);
    } else {
      sender.send(Protocol.INVALID + " " + moveResult.reason());
    }
  }
}