package com.github.kjlee.rankedminesweeper.DTOs;

import java.util.List;

import lombok.Data;

@Data
public class LobbyDTO {
    private String lobbyCode;
    private int gameDuration;
    private Boolean startGame = false;
    private List<String> players;

}
