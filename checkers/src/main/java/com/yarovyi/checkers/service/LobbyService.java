package com.yarovyi.checkers.service;

import org.springframework.stereotype.Service;

import com.yarovyi.checkers.dto.GameResponse;
import com.yarovyi.checkers.dto.LobbyResponse;
import com.yarovyi.checkers.dto.MoveRequest;
import com.yarovyi.checkers.engine.GameEngine;
import com.yarovyi.checkers.engine.GameLobby;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class LobbyService {
    private final Map<Integer, GameLobby> lobbies = new HashMap<>();
    ArrayList<Integer> codes = new ArrayList<Integer>();

    public LobbyService(){
        for (int i = 0; i < 899; i++ ){
        codes.add(100 + i);
    }}

    public boolean lobbyExists(int lobbyId) {
        for (int element : lobbies.keySet()) {
            if (element == lobbyId) {
                return true;
            }
        }
        return false;
    }

    public LobbyResponse createLobby(){
        int lobbyId = codes.get(0);
        codes.remove(0);

        String playerOneToken = UUID.randomUUID().toString();
        String playerTwoToken = UUID.randomUUID().toString();

        GameLobby lobby = new GameLobby(
            new GameEngine(),
            playerOneToken,
            playerTwoToken
        );
        addLobby(lobbyId, lobby);
        
        return new LobbyResponse(true, lobbyId, playerOneToken, 1, null);
    }

    public LobbyResponse joinLobby(int lobbyId){
        if (!lobbyExists(lobbyId)){
            return new LobbyResponse(false, lobbyId, null, 0, null);
        }

        GameLobby lobby = getLobby(lobbyId);

        if (lobby.playerConnected) {
            return new LobbyResponse(false, lobbyId, null, 0, null);
        }

        lobby.playerConnected = true;

        String playerToken = lobby.p2Token;

        return new LobbyResponse(true, lobbyId, playerToken, 2, getLobby(lobbyId).gameEngine.getBoard());
    }

    public LobbyResponse rejoinLobby(int lobbyId){
        if (!lobbyExists(lobbyId)){
            return new LobbyResponse(false, lobbyId, null, 0, null);
        }

        return new LobbyResponse(true, lobbyId, null, 0, getLobby(lobbyId).gameEngine.getBoard());
    }

    public void addLobby(int lobbyId, GameLobby lobby) {
        lobbies.put(lobbyId, lobby);
    }

    public GameLobby getLobby(int lobbyId) {
        return lobbies.get(lobbyId);
    }
    
    public Set<Integer> lobbySet(){
        return lobbies.keySet();
    }

    public GameResponse sendMove(MoveRequest request){
        if (!lobbyExists(request.lobbyId)) {
            return new GameResponse(false, "Lobby does not exist", null, null);
        }

        GameLobby lobby = getLobby(request.lobbyId);

        if (!playerTokenIsValid(lobby, request.playerSide, request.playerToken)) {
            return new GameResponse(
                false,
                "Invalid player token",
                lobby.gameEngine.getBoard(),
                null
            );
        }

        if (lobby.playerConnected){
            return lobby.gameEngine.move(request);
        }
        return new GameResponse(false, "Second player hasn't connected yet!", null, null);
    }

    private boolean playerTokenIsValid(GameLobby lobby, int playerSide, String playerToken) {
        if (playerToken == null) {
            return false;
        }

        if (playerSide == 1) {
            return playerToken.equals(lobby.p1Token);
        }

        if (playerSide == 2) {
            return playerToken.equals(lobby.p2Token);
        }

        return false;
    }
}
