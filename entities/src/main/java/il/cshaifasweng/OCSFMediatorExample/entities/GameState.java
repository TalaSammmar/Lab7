package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    private final char[][] board;
    private final char playerSymbol;
    private final char currentTurn;
    private final boolean gameStarted;
    private final boolean gameOver;
    private final String message;

    public GameState(char[][] board, char playerSymbol,
                     char currentTurn, boolean gameStarted,
                     boolean gameOver, String message) {

        this.board = new char[3][3];

        for (int i = 0; i < 3; i++) {
            this.board[i] = board[i].clone();
        }

        this.playerSymbol = playerSymbol;
        this.currentTurn = currentTurn;
        this.gameStarted = gameStarted;
        this.gameOver = gameOver;
        this.message = message;
    }

    public char[][] getBoard() {
        return board;
    }

    public char getPlayerSymbol() {
        return playerSymbol;
    }

    public char getCurrentTurn() {
        return currentTurn;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getMessage() {
        return message;
    }
}