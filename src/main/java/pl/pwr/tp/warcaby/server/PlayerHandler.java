package pl.pwr.tp.warcaby.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import pl.pwr.tp.warcaby.model.Color;
import pl.pwr.tp.warcaby.model.Game;

public class PlayerHandler implements Runnable {
  private Socket socket;
  private Color color;
  private BufferedReader in;
  private PrintWriter out;
  private PlayerHandler opponent;
  private Game game;

  public PlayerHandler(Socket socket, Color color, Game game) throws IOException {
    this.socket = socket;
    this.color = color;
    this.game = game;
    this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    this.out = new PrintWriter(socket.getOutputStream(), true);
  }

  public void send(String m) {
    out.println(m);
  }

  public void setOpponent(PlayerHandler opponent) {
    this.opponent = opponent;
  }

  public Color getColor() {
    return color;
  }

  public PlayerHandler getOpponent() {
    return opponent;
  }

  @Override
  public void run() {
    try {
      String command = in.readLine();
      while (command != null) {
        try {
          CommandParser.parse(command).execute(game, this);
        } catch (IllegalArgumentException e) {
          send(Protocol.INVALID + " " + e.getMessage());
        }
        command = in.readLine();
      }
    } catch (IOException e) {
      System.out.println("Blad klienta: " + e.getMessage());
    } finally {
      opponent.send(Protocol.OPPONENT_LEFT);
      System.out.println("Gracz " + color + " sie rozlaczyl");
      try {
        socket.close();
      } catch (IOException e) {
        System.out.println("Blad przy rozlaczaniu gracza: " + e.getMessage());
      }
    }
  }
}
