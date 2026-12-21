package com.github.kjlee.rankedminesweeper.models;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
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

    //List of players in the game 
    // TODO: create the player model, player names are stored for now
    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> players = new ArrayList<>();

    public Lobby(String lobbyCode, int gameDuration, Boolean startGame, List<String> players){
        this.lobbyCode = lobbyCode;
        this.gameDuration = gameDuration;
        if (startGame != null) this.startGame = startGame;
        if (players != null) this.players = new ArrayList<>(players);
    }

    @Override
    public String toString(){
        return "Lobby info: {Lobby Code: " + lobbyCode + " Game Duration: " + gameDuration + " isStartGame: " + startGame + " List of Players: " + players; 
    }

}
