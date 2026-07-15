package com.yarovyi.checkers.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.yarovyi.checkers.dto.GameResponse;
import com.yarovyi.checkers.dto.MoveRequest;
import com.yarovyi.checkers.service.LobbyService;

@Controller
public class GameSocketController {
    private final LobbyService lobbyService;
    private final SimpMessagingTemplate messagingTemplate;

    public GameSocketController(LobbyService lobbyService, SimpMessagingTemplate messagingTemplate) {
        this.lobbyService = lobbyService;
        this.messagingTemplate = messagingTemplate;
    }


	@MessageMapping("/move")
	public void move(MoveRequest request) {
        GameResponse response = lobbyService.sendMove(request);


        messagingTemplate.convertAndSend(
            "/lobby/" + request.lobbyId,
            response
        );
    
    }
}

// FIXME rewrite this block for checking whether the lobby is here
    
        /*if (!lobbyService.lobbyExists(request.lobbyId)){
            return new GameResponse(false, "ERROR: LobbyId is non-existent", null);
        }*/