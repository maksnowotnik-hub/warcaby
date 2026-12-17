# Warcaby

Gra w warcaby klasyczne (plansza 8×8) dla dwóch graczy w architekturze klient-serwer.
Projekt na **Technologie programowania**, lista 4, **iteracja 1**.

Serwer pilnuje zasad i stanu gry. Klient konsolowy tylko wysyła ruchy wpisane przez gracza
i rysuje planszę, którą dostaje od serwera.

```
  A B C D E F G H
8 . b . b . b . b
7 b . b . b . b .
6 . b . b . b . b
5 . . . . . . . .
4 . w . . . . . .
3 . . w . w . w .
2 . w . w . w . w
1 w . w . w . w .
```

## Zakres iteracji 1

Zaimplementowane są zasady 1–4 z treści zadania:

- rozstawienie początkowe: po 12 pionów na ciemnych polach w trzech pierwszych rzędach,
- zaczynają białe, potem tury na zmianę,
- ruch piona o jedno pole po skosie do przodu na wolne pole,
- pojedyncze bicie do przodu i do tyłu; zbity pion znika z planszy.

Celowo **nie ma** jeszcze przymusu bicia, bicia wielokrotnego, damek ani końca gry.
Wszystkie ruchy są sprawdzane po stronie serwera.

## Wymagania

- Java 17
- Maven 3
- Git

## Uruchomienie

Pobieramy repozytorium i przechodzimy do jego katalogu:

```
git clone https://github.com/maksnowotnik-hub/warcaby.git
cd warcaby
```

Kompilujemy projekt:

```
mvn clean compile
```

Następnie otwieramy **trzy terminale** w tym samym katalogu.

Terminal 1, serwer (nasłuchuje na porcie `6666`):

```
java -cp target/classes pl.pwr.tp.warcaby.server.Server
```

Terminal 2 i 3, dwóch graczy:

```
java -cp target/classes pl.pwr.tp.warcaby.client.Client
```

Pierwszy podłączony gracz gra białymi, drugi czarnymi. Gra startuje, gdy połączą się obaj.

### Jak grać

- ruch wpisujemy w formacie `skąd-dokąd`, np. `A3-B4` (wielkość liter pól nie ma znaczenia),
- bicie wpisujemy tak samo, np. `B4-D6`,
- niepoprawny ruch kończy się komunikatem `INVALID` z powodem, a plansza się nie zmienia,
- `quit` kończy grę; przeciwnik dostaje wtedy `OPPONENT_LEFT`.

Na planszy `w` to pion biały, `b` to pion czarny, a `.` to puste pole.

## Testy

```
mvn test
```

| Klasa testowa | Co sprawdza |
|---|---|
| `ModelTest` | współrzędne pól, parsowanie ruchów, odrzucanie złego formatu, rozstawienie początkowe |
| `GameTest` | tury, ruchy do przodu, zakaz cofania, bicie w obie strony, nielegalne ruchy nie zmieniają gry, dwa wątki naraz |
| `CommandParserTest` | zamiana tekstu z sieci na komendę i odrzucanie błędnych komunikatów |
| `ProtocolTest` | zamiana planszy na tekst wysyłany do klientów |

## Architektura

Kod jest podzielony na trzy pakiety. Logika gry nie wie nic o sieci, a sieć nie zna zasad warcabów.

| Pakiet | Odpowiedzialność |
|---|---|
| `model` | plansza, pola, piony, ruch, zasady i przebieg gry |
| `server` | przyjmowanie graczy, wątek na każdego gracza, komendy, protokół |
| `client` | połączenie z serwerem, wątek nasłuchu, widok w konsoli |

Serwer przyjmuje dwóch graczy, tworzy dla nich wspólny obiekt `Game` i uruchamia po jednym wątku
(`PlayerHandler`) na gracza. `Game.makeMove` jest `synchronized`, więc dwa wątki nie zepsują planszy.
Klient ma dwa wątki: główny czyta klawiaturę, a `ServerListener` czeka na wiadomości od serwera.

### Diagram klas: model

```mermaid
classDiagram
  class Game {
    -Board board
    -MoveValidator validator
    -Color currentTurn
    +Game()
    +Game(MoveValidator validator)
    +makeMove(Color who, Move move) MoveResult
    +getCurrentTurn() Color
    +getBoard() Board
  }
  class Board {
    +int SIZE$
    -Field[][] fields
    +getField(Position position) Field
    +movePiece(Position from, Position to)
    +removePiece(Position position)
  }
  class Field {
    -Position position
    -Piece piece
    +isEmpty() boolean
    +getPiece() Piece
    +setPiece(Piece piece)
  }
  class Piece {
    -Color color
    +getColor() Color
  }
  class Color {
    <<enumeration>>
    WHITE
    BLACK
    +opposite() Color
  }
  class Position {
    <<record>>
    +int col
    +int row
    +parse(String text) Position$
    +isDark() boolean
  }
  class Move {
    <<record>>
    +Position from
    +Position to
    +parse(String text) Move$
  }
  class MoveResult {
    <<record>>
    +boolean valid
    +String reason
    +Position captured
    +accepted(Position captured) MoveResult$
    +rejected(String reason) MoveResult$
  }
  class MoveValidator {
    <<interface>>
    +validate(Board board, Color who, Move move) MoveResult
  }
  class BasicMoveValidator {
    +validate(Board board, Color who, Move move) MoveResult
  }

  Game "1" *-- "1" Board
  Game --> MoveValidator
  Game ..> Move
  Game ..> MoveResult
  Board "1" *-- "64" Field
  Field "1" o-- "0..1" Piece
  Field --> Position
  Piece --> Color
  Move --> Position
  MoveValidator <|.. BasicMoveValidator
```

### Diagram klas: serwer i klient

```mermaid
classDiagram
  class Server {
    +main(String[] args)$
  }
  class PlayerHandler {
    <<Runnable>>
    -Socket socket
    -Color color
    -Game game
    -PlayerHandler opponent
    +run()
    +send(String message)
    +setOpponent(PlayerHandler opponent)
    +getColor() Color
    +getOpponent() PlayerHandler
  }
  class CommandParser {
    +parse(String line) Command$
  }
  class Command {
    <<interface>>
    +execute(Game game, PlayerHandler sender)
  }
  class MoveCommand {
    -Move move
    +execute(Game game, PlayerHandler sender)
  }
  class Protocol {
    <<utility>>
    +encodeBoard(Board board) String$
  }
  class Client {
    +main(String[] args)$
  }
  class ServerConnection {
    -PrintWriter out
    +sendMove(String move)
  }
  class ServerListener {
    <<Runnable>>
    -BufferedReader in
    -BoardView boardView
    +run()
  }
  class BoardView {
    <<interface>>
    +showBoard(String state)
    +showMessage(String text)
  }
  class ConsoleBoardView {
    +showBoard(String state)
    +showMessage(String text)
  }

  Server ..> PlayerHandler : tworzy 2 na grę
  PlayerHandler --> PlayerHandler : przeciwnik
  PlayerHandler ..> CommandParser
  CommandParser ..> Command : tworzy
  Command <|.. MoveCommand
  MoveCommand ..> Protocol
  Client ..> ServerConnection
  Client ..> ServerListener : osobny wątek
  ServerListener --> BoardView
  BoardView <|.. ConsoleBoardView
```

`PlayerHandler`, `MoveCommand` i `Protocol` korzystają z klas `Game`, `Board`, `Move` i `Color` z pakietu `model`.

### Diagram sekwencji: jeden ruch

```mermaid
sequenceDiagram
  actor Bialy as Gracz biały
  participant KB as Client (biały)
  participant PH as PlayerHandler (biały)
  participant G as Game
  participant V as BasicMoveValidator
  participant KC as Client (czarny)

  Bialy->>KB: wpisuje A3-B4
  KB->>PH: MOVE A3-B4
  PH->>PH: CommandParser.parse() tworzy MoveCommand
  PH->>G: makeMove(WHITE, A3-B4)
  G->>V: validate(board, WHITE, A3-B4)
  V-->>G: MoveResult (valid)
  G->>G: przesuwa piona, zmienia turę
  G-->>PH: MoveResult (valid)
  PH->>KB: BOARD ... i OPPONENT_TURN
  PH->>KC: BOARD ... i YOUR_TURN
  Note over KB,KC: obaj klienci rysują nową planszę
```

Jeśli ruch jest niepoprawny, `validate` zwraca powód odrzucenia, plansza się nie zmienia,
a tylko nadawca dostaje `INVALID <powód>`.

## Wzorce projektowe

| Wzorzec | Gdzie | Po co |
|---|---|---|
| **Strategy** | `MoveValidator`, `BasicMoveValidator` | Zasady ruchu są wymienne. W kolejnej iteracji dojdą damki, przymus bicia i bicie wielokrotne: piszemy nowy walidator, a `Game` się nie zmienia. |
| **Command** | `Command`, `MoveCommand` | Każda prośba gracza to obiekt z metodą `execute`. Poddanie się albo propozycja remisu to później jedna nowa klasa. |
| **Simple Factory** | `CommandParser` | Jedno miejsce, które z tekstu z sieci tworzy odpowiednią komendę. |

## Autorzy

| Osoba | Zakres |
|---|---|
| [Siwy2006](https://github.com/Siwy2006) | logika gry: pakiet `model` i jego testy |
| [maksnowotnik-hub](https://github.com/maksnowotnik-hub) | serwer, klient i konsola: pakiety `server`, `client` i ich testy |

Wspólnie: projekt architektury, diagramy UML i ta dokumentacja.
