package com.github.kjlee.rankedminesweeper.DTOs;

import java.util.ArrayList;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LobbyDTO {
    private String lobbyCode;
    private int gameDuration;
    private Boolean startGame = false;
    private ArrayList<?> players;

}
