package pl.pwr.tp.warcaby.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import pl.pwr.tp.warcaby.model.Color;
import pl.pwr.tp.warcaby.model.Game;

public class Server {
  public static void main(String[] args) {
    int port = 6666;

    try (ServerSocket server = new ServerSocket(port)) {
      System.out.println("Serwer dziala i nasluchuje na porcie: " + port);

      while (true) {
        Game game = new Game();

        Socket white = server.accept();
        System.out.println("Podlaczono nowego gracza z IP: " + white.getInetAddress());
        PlayerHandler whitehandler = new PlayerHandler(white, Color.WHITE, game);
        whitehandler.send("WELCOME WHITE");
        whitehandler.send("WAITING");

        Socket black = server.accept();
        System.out.println("Podlaczono nowego gracza z IP: " + black.getInetAddress());
        PlayerHandler blackhandler = new PlayerHandler(black, Color.BLACK, game);
        blackhandler.send("WELCOME BLACK");

        whitehandler.setOpponent(blackhandler);
        blackhandler.setOpponent(whitehandler);

        new Thread(blackhandler).start();
        new Thread(whitehandler).start();
      }
    } catch (IOException e) {
      System.out.println("Blad serwera: " + e.getMessage());
    }
  }
}
