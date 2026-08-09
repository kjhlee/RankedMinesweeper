package com.github.kjlee.rankedminesweeper.models;

import java.util.ArrayList;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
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
    // TODO: create the player model
    private ArrayList<?> players;

    @Override
    public String toString(){
        return "Lobby info: {Lobby Code: " + lobbyCode + " Game Duration: " + gameDuration + " isStartGame: " + startGame + " List of Players: " + players; 
    }

}
