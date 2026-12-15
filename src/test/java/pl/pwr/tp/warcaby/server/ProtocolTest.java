package pl.pwr.tp.warcaby.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import pl.pwr.tp.warcaby.model.Board;
import pl.pwr.tp.warcaby.model.Color;
import pl.pwr.tp.warcaby.model.Game;
import pl.pwr.tp.warcaby.model.Move;

class ProtocolTest {

  @Test
  void encodesExactly64Fields() {
    assertEquals(64, Protocol.encodeBoard(new Board()).length());
  }

  @Test
  void encodesInitialLayout() {
    String expected = ".b.b.b.b"
        + "b.b.b.b."
        + ".b.b.b.b"
        + "........"
        + "........"
        + "w.w.w.w."
        + ".w.w.w.w"
        + "w.w.w.w.";
    assertEquals(expected, Protocol.encodeBoard(new Board()));
  }

  @Test
  void encodingFollowsMove() {
    Game game = new Game();
    assertTrue(game.makeMove(Color.WHITE, Move.parse("A3-B4")).valid());
    String encoded = Protocol.encodeBoard(game.getBoard());
    assertEquals('.', encoded.charAt(40)); // A3: szosty wiersz od gory, pierwsza kolumna
    assertEquals('w', encoded.charAt(33)); // B4: piaty wiersz od gory, druga kolumna
  }
}
