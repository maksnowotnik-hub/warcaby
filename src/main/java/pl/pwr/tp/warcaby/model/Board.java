package pl.pwr.tp.warcaby.model;

/** Plansza przechowuje pola w kolejności [wiersz][kolumna]. */
public class Board {
  public static final int SIZE = 8;
  private final Field[][] fields = new Field[SIZE][SIZE];

  /** Białe zaczynają na liniach 1–3, czarne na liniach 6–8. */
  public Board() {
    for (int row = 0; row < SIZE; row++) {
      for (int col = 0; col < SIZE; col++) {
        Position position = new Position(col, row);
        Field field = new Field(position);
        fields[row][col] = field;
        if (position.isDark() && (row < 3 || row >= SIZE - 3)) {
          field.setPiece(new Piece(row < 3 ? Color.WHITE : Color.BLACK));
        }
      }
    }
  }

  /** Kopiujemy pola. Niezmienne piony i pozycje można współdzielić. */
  Board(Board source) {
    for (int row = 0; row < SIZE; row++) {
      for (int col = 0; col < SIZE; col++) {
        Field original = source.fields[row][col];
        Field copy = new Field(original.getPosition());
        copy.setPiece(original.getPiece());
        fields[row][col] = copy;
      }
    }
  }

  public Field getField(Position position) {
    return fields[position.row()][position.col()];
  }

  /** Wykonuje przesunięcie zatwierdzone wcześniej przez walidator. */
  public void movePiece(Position from, Position to) {
    Field start = getField(from);
    Field end = getField(to);
    if (start.isEmpty() || !end.isEmpty()) {
      throw new IllegalStateException("Nie można przesunąć pionka");
    }
    end.setPiece(start.getPiece());
    start.setPiece(null);
  }

  public void removePiece(Position position) {
    getField(position).setPiece(null);
  }
}
