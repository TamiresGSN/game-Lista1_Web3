package com.catchgame;

import java.util.ArrayList;
import java.util.List;

public class Game {
    private int[][] board = new int[8][8];
    private int currentPlayer = 1;
    private boolean isFinished = false;
    private int scoreP1 = 0;
    private int scoreP2 = 0;
    private String message = "";

    public Game() {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board[i][j] = 0;
            }
        }
    }

    public synchronized boolean makeMove(int player, int row, int col) {
        if (isFinished || player != currentPlayer) return false;

        if (player == 1) { 
            if (row >= 7 || board[row][col] != 0 || board[row + 1][col] != 0) {
                return false;
            }
            board[row][col] = 1;
            board[row + 1][col] = 1;
        } else { 
            if (col >= 7 || board[row][col] != 0 || board[row][col + 1] != 0) {
                return false;
            }
            board[row][col] = 2;
            board[row][col + 1] = 2;
        }

        checkCaptures(player);
        updateScores();
        
        if (!canMove(player == 1 ? 2 : 1)) {
            isFinished = true;
            determineWinner();
        } else {
            currentPlayer = (player == 1) ? 2 : 1;
        }
        
        return true;
    }

    private void checkCaptures(int player) {
        boolean[][] visited = new boolean[8][8];
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board[i][j] == 0 && !visited[i][j]) {
                    List<int[]> region = new ArrayList<>();
                    boolean isClosed = exploreRegion(i, j, visited, region);
                    if (isClosed && region.size() <= 3) {
                        for (int[] pos : region) {
                            board[pos[0]][pos[1]] = player + 2; 
                        }
                    }
                }
            }
        }
    }

    private boolean exploreRegion(int r, int c, boolean[][] visited, List<int[]> region) {
        if (r < 0 || r >= 8 || c < 0 || c >= 8) return true;
        if (visited[r][c] || board[r][c] != 0) return true;

        visited[r][c] = true;
        region.add(new int[]{r, c});

        exploreRegion(r + 1, c, visited, region);
        exploreRegion(r - 1, c, visited, region);
        exploreRegion(r, c + 1, visited, region);
        exploreRegion(r, c - 1, visited, region);
        
        return true;
    }

    private void updateScores() {
        scoreP1 = 0;
        scoreP2 = 0;
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (board[i][j] == 3) scoreP1++; 
                if (board[i][j] == 4) scoreP2++; 
            }
        }
    }

    private boolean canMove(int player) {
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                if (player == 1) {
                    if (i < 7 && board[i][j] == 0 && board[i+1][j] == 0) return true;
                } else {
                    if (j < 7 && board[i][j] == 0 && board[i][j+1] == 0) return true;
                }
            }
        }
        return false;
    }

    private void determineWinner() {
        if (scoreP1 > scoreP2) message = "Jogador 1 Venceu!";
        else if (scoreP2 > scoreP1) message = "Jogador 2 Venceu!";
        else message = "Empate!";
    }

    public int[][] getBoard() { return board; }
    public int getCurrentPlayer() { return currentPlayer; }
    public boolean isFinished() { return isFinished; }
    public int getScoreP1() { return scoreP1; }
    public int getScoreP2() { return scoreP2; }
    public String getMessage() { return message; }
}