package pl.pwr.tp.warcaby.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pl.pwr.tp.warcaby.model.Color.BLACK;
import static pl.pwr.tp.warcaby.model.Color.WHITE;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GameTest {
  private final Game game = new Game();

  private MoveResult play(String text) {
    Color player = game.getCurrentTurn();
    MoveResult result = game.makeMove(player, Move.parse(text));
    assertTrue(result.valid(), text + " " + result.reason());
    assertEquals(player.opposite(), game.getCurrentTurn());
    return result;
  }

  private Piece pieceAt(String text) {
    return game.getBoard().getField(Position.parse(text)).getPiece();
  }

  @Test
  void turnsAndPieces() {
    assertEquals(WHITE, game.getCurrentTurn());
    assertFalse(game.makeMove(BLACK, Move.parse("B6-A5")).valid());
    assertNull(play("A3-B4").captured());
    assertNull(pieceAt("A3"));
    assertEquals(WHITE, pieceAt("B4").getColor());
    assertFalse(game.makeMove(WHITE, Move.parse("C3-D4")).valid());
    play("B6-A5");
    assertEquals(BLACK, pieceAt("A5").getColor());
    assertEquals(WHITE, game.getCurrentTurn());
  }

  @ParameterizedTest
  @ValueSource(strings = {"B6-A5", "A3-B2", "A3-A3", "A3-A5", "A3-C5", "A3-D6",
      "B4-A5", "A3-A4", "B2-D4", "A3-D4", "B3-C4"})
  void illegalMovesLeaveGameUnchanged(String text) {
    Board before = game.getBoard();
    MoveResult result = game.makeMove(WHITE, Move.parse(text));
    assertFalse(result.valid());
    assertFalse(result.reason().isBlank());
    assertNull(result.captured());
    assertEquals(WHITE, game.getCurrentTurn());
    Board after = game.getBoard();
    for (int row = 0; row < 8; row++) {
      for (int col = 0; col < 8; col++) {
        Position pos = new Position(col, row);
        assertEquals(before.getField(pos).getPiece(), after.getField(pos).getPiece());
      }
    }
  }

  @Test
  void cannotWalkBackwardsEvenToEmptyField() {
    play("A3-B4");
    play("B6-A5");
    assertFalse(game.makeMove(WHITE, Move.parse("B4-A3")).valid());
    play("C3-D4");
    assertFalse(game.makeMove(BLACK, Move.parse("A5-B6")).valid());
  }

  @Test
  void bothColorsCanCaptureForward() {
    play("A3-B4");
    play("D6-C5");
    assertEquals(Position.parse("C5"), play("B4-D6").captured());
    assertNull(pieceAt("C5"));
    assertNull(pieceAt("B4"));
    assertEquals(WHITE, pieceAt("D6").getColor());
    assertEquals(Position.parse("D6"), play("E7-C5").captured());
    assertNull(pieceAt("D6"));
    assertEquals(BLACK, pieceAt("C5").getColor());
  }

  @Test
  void backwardCaptureAfterVacatingLandingField() {
    play("A3-B4");
    play("D6-E5");
    play("B4-C5");
    play("E5-D4");
    assertFalse(game.makeMove(WHITE, Move.parse("C5-E3")).valid());
    play("E3-F4");
    play("H6-G5");
    assertEquals(Position.parse("D4"), play("C5-E3").captured());
    assertNull(pieceAt("D4"));
    assertEquals(WHITE, pieceAt("E3").getColor());
  }

  @Test
  void captureIsOptional() {
    play("A3-B4");
    play("D6-C5");
    play("G3-H4");
    assertEquals(BLACK, pieceAt("C5").getColor());
  }

  @Test
  void boardSnapshotIsIndependent() {
    Board snapshot = game.getBoard();
    snapshot.removePiece(Position.parse("C3"));
    play("A3-B4");
    assertEquals(WHITE, pieceAt("C3").getColor());
    assertTrue(snapshot.getField(Position.parse("B4")).isEmpty());
  }

  @Test
  void onlyOneWhiteMoveCanSucceedInSameTurn() throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      Future<Boolean> first = pool.submit(() -> {
        start.await();
        return game.makeMove(WHITE, Move.parse("A3-B4")).valid();
      });
      Future<Boolean> second = pool.submit(() -> {
        start.await();
        return game.makeMove(WHITE, Move.parse("G3-H4")).valid();
      });
      start.countDown();
      assertTrue(first.get(3, TimeUnit.SECONDS) ^ second.get(3, TimeUnit.SECONDS));
      assertTrue((pieceAt("B4") == null) ^ (pieceAt("H4") == null));
      assertEquals(BLACK, game.getCurrentTurn());
    } finally {
      pool.shutdownNow();
    }
  }
}
