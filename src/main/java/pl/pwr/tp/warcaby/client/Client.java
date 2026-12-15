package pl.pwr.tp.warcaby.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
  public static void main(String[] args) {
    int port = 6666;
    try (Socket socket = new Socket("localhost", port);
        Scanner scanner = new Scanner(System.in)) {
      BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
      PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
      ServerConnection serverConnection = new ServerConnection(out);

      BoardView view = new ConsoleBoardView();
      ServerListener serverListener = new ServerListener(in, view);
      new Thread(serverListener).start();

      while (scanner.hasNextLine()) {
        String line = scanner.nextLine();
        if (line.equalsIgnoreCase("quit")) {
          break;
        }
        serverConnection.sendMove(line);
      }

    } catch (IOException e) {
      System.out.println("Blad polaczenia klienta: " + e.getMessage());
    }
  }
}
