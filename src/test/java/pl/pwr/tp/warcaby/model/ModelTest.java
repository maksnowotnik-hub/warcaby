package pl.pwr.tp.warcaby.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ModelTest {
  @Test
  void coordinatesAndNotation() {
    assertEquals(new Position(0, 0), Position.parse("A1"));
    assertEquals(new Position(7, 7), Position.parse("H8"));
    assertEquals("A3-B4", Move.parse("a3-b4").toString());
    assertTrue(Position.parse("A3").isDark());
    assertThrows(IllegalArgumentException.class, () -> new Position(-1, 0));
    assertThrows(IllegalArgumentException.class, () -> new Position(0, 8));
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"", "Z9-K2", "A0-B1", "A3-I4", "A3-B9", "A3B4", "A3:B4", "A3-B4-C5"})
  void rejectsMalformedMoves(String text) {
    assertThrows(IllegalArgumentException.class, () -> Move.parse(text));
  }

  @Test
  void initialLayoutFromTopToBottom() {
    Board board = new Board();
    StringBuilder actual = new StringBuilder();
    for (int row = 7; row >= 0; row--) {
      for (int col = 0; col < 8; col++) {
        Position position = new Position(col, row);
        Field field = board.getField(position);
        assertEquals(position, field.getPosition());
        if (field.isEmpty()) {
          actual.append('.');
        } else {
          assertTrue(position.isDark());
          actual.append(field.getPiece().getColor() == Color.WHITE ? 'w' : 'b');
        }
      }
    }
    assertEquals(".b.b.b.b" + "b.b.b.b." + ".b.b.b.b" + "........"
        + "........" + "w.w.w.w." + ".w.w.w.w" + "w.w.w.w.", actual.toString());
  }
}
