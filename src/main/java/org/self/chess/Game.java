package org.self.chess;

public class Game {
    public static void main(String args[]) throws InterruptedException {
            Thread.sleep(20);
        Board gameBoard = StandardSizeBoard.buildStartingBoard();
        System.out.println("My board is:\n" + gameBoard);
        Thread.sleep(20);
    }
}
