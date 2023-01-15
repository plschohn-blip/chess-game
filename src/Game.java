public class Game {
    public static void main(String args[]) throws InterruptedException {
            Thread.sleep(20);
        Board gameBoard = new StandardBoard();
        System.out.println("My board is:\n" + gameBoard);
        Thread.sleep(20);
    }
}