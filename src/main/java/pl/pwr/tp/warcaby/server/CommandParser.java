package pl.pwr.tp.warcaby.server;

import pl.pwr.tp.warcaby.model.Move;

public class CommandParser {

  private CommandParser() {
  }

  public static Command parse(String line) {
    String[] commands = line.split(" ", 2);
    if (commands[0].equals(Protocol.MOVE) && commands.length == 2) {
      return new MoveCommand(Move.parse(commands[1]));
    } else {
      throw new IllegalArgumentException("Nie poprawna komenda, powinno byc np. MOVE A3-B4");
    }
  }
}
