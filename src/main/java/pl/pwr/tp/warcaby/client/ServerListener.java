package pl.pwr.tp.warcaby.client;

import java.io.BufferedReader;
import java.io.IOException;

public class ServerListener implements Runnable {

  private BufferedReader in;

  public ServerListener(BufferedReader in) {
    this.in = in;
  }

  @Override
  public void run() {
    try {
      while (true) {
        String line = in.readLine();
        if (line == null) {
          break;
        }
        System.out.println(line);
      }
    } catch (IOException e) {
      // socket zamkniety(komunikat mamy w finally)
    } finally {
      System.out.println("Rozlaczono z serwerem");
    }
  }
}
