package pl.pwr.tp.warcaby.client;

import java.io.PrintWriter;

import pl.pwr.tp.warcaby.server.Protocol;

public class ServerConnection {

  private PrintWriter out;

  public ServerConnection(PrintWriter out) {
    this.out = out;
  }

  public void sendMove(String move) {
    out.println(Protocol.MOVE + " " + move);
  }
}
