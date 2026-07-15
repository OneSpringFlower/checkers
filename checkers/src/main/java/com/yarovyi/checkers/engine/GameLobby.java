package com.yarovyi.checkers.engine;

public class GameLobby {
    public GameEngine gameEngine;

    public String p1Token;
    public String p2Token;
    public Boolean playerConnected = false;

    public GameLobby(GameEngine gameEngine, String p1Token, String p2Token) {
        this.gameEngine = gameEngine;

        this.p1Token = p1Token;
        this.p2Token = p2Token;
    }
}