package pl.pwr.tp.warcaby.server;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CommandParserTest {

  @Test
  void parsesValidMove() {
    Command command = CommandParser.parse("MOVE A3-B4");
    assertInstanceOf(MoveCommand.class, command);
  }

  @Test
  void acceptsLowercaseFields() {
    Command command = CommandParser.parse("MOVE a3-b4");
    assertInstanceOf(MoveCommand.class, command);
  }

  @Test
  void rejectsUnknownCommand() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("MVOE A3-B4"));
  }

  @Test
  void rejectsLowercaseCommand() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("move A3-B4"));
  }

  @Test
  void rejectsFieldOutsideBoard() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("MOVE Z3-V4"));
  }

  @Test
  void rejectsRowOutsideBoard() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("MOVE A9-B4"));
  }

  @Test
  void rejectsMoveWithoutDash() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("MOVE A3B4"));
  }

  @Test
  void rejectsExtraTextAfterMove() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("MOVE A3-B4 B4-C5"));
  }

  @Test
  void rejectsMoveWithoutArgument() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("MOVE"));
  }

  @Test
  void rejectsMoveWithEmptyArgument() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse("MOVE "));
  }

  @Test
  void rejectsEmptyLine() {
    assertThrows(IllegalArgumentException.class, () -> CommandParser.parse(""));
  }
}
