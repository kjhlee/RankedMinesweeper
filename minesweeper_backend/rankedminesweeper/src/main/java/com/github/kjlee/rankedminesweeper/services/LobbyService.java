package com.github.kjlee.rankedminesweeper.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.github.kjlee.rankedminesweeper.enums.Difficulty;
import com.github.kjlee.rankedminesweeper.models.Lobby;
import com.github.kjlee.rankedminesweeper.repository.LobbyRepo;

@Service
public class LobbyService {

    @Autowired
    private LobbyRepo lobbyRepo;

    public Lobby createLobby(String lobbyCode, int gameDuration, Boolean startGame, List<String> players,
        Difficulty difficulty, int numberOfBoards
    ){
        if (difficulty == null) throw new IllegalArgumentException("difficulty is required");
        validateBoards(numberOfBoards, difficulty.getCols(), difficulty.getRows(), difficulty.getNumMines());
        Lobby newLobby = new Lobby(lobbyCode, gameDuration, startGame, players, difficulty, numberOfBoards);
        return lobbyRepo.save(newLobby);
    }

    public Lobby createCustomLobby(String lobbyCode, int gameDuration, Boolean startGame, List<String> players,
        int numberOfBoards, int boardX, int boardY, int mineCount
    ){
        validateBoards(numberOfBoards, boardX, boardY, mineCount);
        Lobby newLobby = new Lobby(lobbyCode, gameDuration, startGame, players, numberOfBoards, boardX, boardY, mineCount);
        return lobbyRepo.save(newLobby);
    }

    // catch bad settings when the lobby is made, instead of when the match starts
    private void validateBoards(int numberOfBoards, int boardX, int boardY, int mineCount){
        if (numberOfBoards < 1) throw new IllegalArgumentException("numberOfBoards must be at least 1");
        if (boardX < 1 || boardY < 1) throw new IllegalArgumentException("boardX and boardY must be at least 1");
        if (mineCount < 0 || mineCount >= boardX * boardY)
            throw new IllegalArgumentException("mineCount must be between 0 and " + (boardX * boardY - 1));
    }

    public List<Lobby> getAllLobbies(){
        return lobbyRepo.findAll();
    }

    public Optional<Lobby> getLobbyById(Long id){
        return lobbyRepo.findById(id);
    }

    public Optional<Lobby> updateLobby(Long id, String lobbyCode, int gameDuration, Boolean startGame, List<String> players){
        return lobbyRepo.findById(id).map(lobby -> {
            lobby.setLobbyCode(lobbyCode);
            lobby.setGameDuration(gameDuration);
            lobby.setStartGame(startGame);
            lobby.setPlayers(players);
            return lobbyRepo.save(lobby);
        });
    }

    public boolean deleteLobby(Long id){
        if(!lobbyRepo.existsById(id)) return false;
        lobbyRepo.deleteById(id);
        return true;
    }
}
