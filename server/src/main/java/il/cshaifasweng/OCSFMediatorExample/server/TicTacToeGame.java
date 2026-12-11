package il.cshaifasweng.OCSFMediatorExample.server;

import java.util.Arrays;
import java.util.Random;

public class TicTacToeGame {

    private final char[][] board = new char[3][3];
    private char currentTurn;
    private char winner;
    private boolean gameOver;

    public TicTacToeGame() {
        reset();
    }

    public void reset() {
        for (char[] row : board) {
            Arrays.fill(row, ' ');
        }

        currentTurn = new Random().nextBoolean() ? 'X' : 'O';
        winner = ' ';
        gameOver = false;
    }

    public boolean makeMove(int row, int col, char symbol) {

        if (gameOver || symbol != currentTurn) {
            return false;
        }

        if (row < 0 || row >= 3 || col < 0 || col >= 3) {
            return false;
        }

        if (board[row][col] != ' ') {
            return false;
        }

        board[row][col] = symbol;

        if (checkWinner(symbol)) {
            winner = symbol;
            gameOver = true;
        } else if (isBoardFull()) {
            gameOver = true;
        } else {
            currentTurn = (currentTurn == 'X') ? 'O' : 'X';
        }

        return true;
    }

    private boolean checkWinner(char symbol) {

        for (int i = 0; i < 3; i++) {

            if (board[i][0] == symbol &&
                    board[i][1] == symbol &&
                    board[i][2] == symbol) {
                return true;
            }

            if (board[0][i] == symbol &&
                    board[1][i] == symbol &&
                    board[2][i] == symbol) {
                return true;
            }
        }

        if (board[0][0] == symbol &&
                board[1][1] == symbol &&
                board[2][2] == symbol) {
            return true;
        }

        return board[0][2] == symbol &&
                board[1][1] == symbol &&
                board[2][0] == symbol;
    }

    private boolean isBoardFull() {
        for (char[] row : board) {
            for (char cell : row) {
                if (cell == ' ') {
                    return false;
                }
            }
        }

        return true;
    }

    public char[][] getBoard() {
        char[][] copy = new char[3][3];

        for (int i = 0; i < 3; i++) {
            copy[i] = board[i].clone();
        }

        return copy;
    }

    public char getCurrentTurn() {
        return currentTurn;
    }

    public char getWinner() {
        return winner;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}