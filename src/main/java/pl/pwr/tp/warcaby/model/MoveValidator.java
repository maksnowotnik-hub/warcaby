package pl.pwr.tp.warcaby.model;

/** Strategia sprawdzania zasad ruchu bez modyfikowania planszy. */
public interface MoveValidator {
  MoveResult validate(Board board, Color who, Move move);
}
