package com.yarovyi.checkers.controller;

import org.springframework.web.bind.annotation.*;

import com.yarovyi.checkers.dto.LobbyResponse;
import com.yarovyi.checkers.service.LobbyService;

@CrossOrigin(origins = "*")
@RestController
public class GameRestController {
    public final LobbyService lobbyService;

    public GameRestController(LobbyService lobbyService){
        this.lobbyService = lobbyService;
    }

    @PostMapping("/createLobby")
    public LobbyResponse createLobby(){
        return lobbyService.createLobby();
    }

    @PostMapping("/joinLobby")
    public LobbyResponse joinLobby(@RequestBody String joinReq){
        int lobbyId = Integer.parseInt(joinReq);

        return lobbyService.joinLobby(lobbyId);
    }

    @PostMapping("/rejoinLobby")
    public LobbyResponse rejoinLobby(@RequestBody String joinReq){
        int lobbyId = Integer.parseInt(joinReq);
        
        return lobbyService.rejoinLobby(lobbyId);
    }
}