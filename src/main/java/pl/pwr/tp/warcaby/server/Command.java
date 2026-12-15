package pl.pwr.tp.warcaby.server;

import pl.pwr.tp.warcaby.model.Game;

public interface Command {
  public void execute(Game game, PlayerHandler sender);
}
