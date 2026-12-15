package pl.pwr.tp.warcaby.server;

import pl.pwr.tp.warcaby.model.Game;
import pl.pwr.tp.warcaby.model.Move;

public class MoveCommand implements Command {
  private Move move;

  public MoveCommand(Move move) {
    this.move = move;
  }

  @Override
  public void execute(Game game, PlayerHandler sender) {

  }
}
