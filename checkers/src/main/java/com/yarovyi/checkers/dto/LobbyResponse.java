package com.yarovyi.checkers.dto;

public class LobbyResponse {
    public boolean success;
    public int lobbyId;
    public String playerToken;
    public int player;
    public int[][] board;

    public LobbyResponse(boolean success, int lobbyId, String playerToken, Integer player, int[][] board) {
        this.success = success;
        this.lobbyId = lobbyId;
        this.playerToken = playerToken;
        this.player = player;
        this.board = board;
    }
}