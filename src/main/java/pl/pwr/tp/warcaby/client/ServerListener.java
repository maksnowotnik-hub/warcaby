package pl.pwr.tp.warcaby.client;

import java.io.BufferedReader;
import java.io.IOException;

import pl.pwr.tp.warcaby.server.Protocol;

public class ServerListener implements Runnable {

  private BufferedReader in;
  private BoardView boardView;

  public ServerListener(BufferedReader in, BoardView boardView) {
    this.in = in;
    this.boardView = boardView;
  }

  @Override
  public void run() {
    try {
      while (true) {
        String line = in.readLine();
        if (line == null) {
          break;
        }
        if (line.startsWith(Protocol.BOARD)) {
          boardView.showBoard(line.substring(Protocol.BOARD.length() + 1));
        } else {
          boardView.showMessage(line);
        }
      }
    } catch (IOException e) {
      // socket zamkniety(komunikat mamy w finally)
    } finally {
      boardView.showMessage("Rozlaczono z serwerem");
    }
  }
}
