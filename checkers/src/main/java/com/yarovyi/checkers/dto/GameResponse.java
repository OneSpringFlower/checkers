package com.yarovyi.checkers.dto;
import com.yarovyi.checkers.engine.Winner;

public class GameResponse {
    public boolean success;
    public String message;
    public int[][] board;
    public Winner sideWon;

    public GameResponse(boolean success, String message, int[][] board, Winner sideWon) {
        this.success = success;
        this.message = message;
        this.board = board;
        this.sideWon = sideWon;
    }
}