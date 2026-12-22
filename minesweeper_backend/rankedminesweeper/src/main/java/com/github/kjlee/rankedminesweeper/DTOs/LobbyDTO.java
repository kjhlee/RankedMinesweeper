package com.github.kjlee.rankedminesweeper.DTOs;

import java.util.List;

import com.github.kjlee.rankedminesweeper.enums.Difficulty;

import lombok.Data;

@Data
public class LobbyDTO {
    private String lobbyCode;
    private int gameDuration;
    private Boolean startGame = false;
    private List<String> players;

    // Number of boards per player
    private int numberOfBoards;

    // Set a difficulty for a preset board, or leave it out and set boardX/boardY/mineCount for a custom board
    private Difficulty difficulty;
    private int boardX;
    private int boardY;
    private int mineCount;

}
