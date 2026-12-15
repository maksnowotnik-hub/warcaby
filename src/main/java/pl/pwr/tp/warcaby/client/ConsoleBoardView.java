package pl.pwr.tp.warcaby.client;

public class ConsoleBoardView implements BoardView {

  @Override
  public void showBoard(String state) {
    System.out.print("  A B C D E F G H\n");
    for (int i = 0; i < state.length(); i++) {
      if (i % 8 == 0) {
        System.out.print(8 - (i / 8) + " ");
      }
      System.out.print(state.charAt(i) + " ");
      if (i % 8 == 7) {
        System.out.print("\n");
      }
    }
  }

  @Override
  public void showMessage(String text) {
    System.out.println(text);
  }
}
