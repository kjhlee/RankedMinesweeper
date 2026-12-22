package com.github.kjlee.rankedminesweeper.models;

import java.util.ArrayList;
import java.util.List;

import com.github.kjlee.rankedminesweeper.enums.Difficulty;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Lobby {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LobbyCode to join game
    private String lobbyCode;

    //How long the game will be, duration will be passed into timerService
    private int gameDuration;

    // start the game when set to true
    private Boolean startGame = false;

    //Game difficulty, null for a custom board. Stored as "EASY"/"MEDIUM"/"HARD" in the DB
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    // Number of boards per player
    private int numberOfBoards;

    // Board size for every board, always set (copied from the difficulty or custom)
    private int boardX;
    private int boardY;

    // Mines for each board
    private int mineCount;

    //List of players in the game 
    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> players = new ArrayList<>();

    // Preset board: board size and mines come from the difficulty
    public Lobby(String lobbyCode, int gameDuration, Boolean startGame, List<String> players,
        Difficulty difficulty, int numberOfBoards
    ){
        this(lobbyCode, gameDuration, startGame, players,
            numberOfBoards, difficulty.getCols(), difficulty.getRows(), difficulty.getNumMines());
        this.difficulty = difficulty;
    }

    // Custom board
    public Lobby(String lobbyCode, int gameDuration, Boolean startGame, List<String> players,
        int numberOfBoards, int boardX, int boardY, int mineCount
    ){
        this.lobbyCode = lobbyCode;
        this.gameDuration = gameDuration;
        this.numberOfBoards = numberOfBoards;
        this.boardX = boardX;
        this.boardY = boardY;
        this.mineCount = mineCount;
        if (startGame != null) this.startGame = startGame;
        if (players != null) this.players = new ArrayList<>(players);
    }

    @Override
    public String toString(){
        return "Lobby info: {Lobby Code: " + lobbyCode + " Game Duration: " + gameDuration + " isStartGame: " + startGame + " List of Players: " + players; 
    }

}
