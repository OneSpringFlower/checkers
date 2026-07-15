package com.yarovyi.checkers.dto;

public class MoveRequest {
    public int fromRow;
    public int fromCol;
    public int toRow;
    public int toCol;

    public int lobbyId;
    public int playerSide;
    public String playerToken;
}
