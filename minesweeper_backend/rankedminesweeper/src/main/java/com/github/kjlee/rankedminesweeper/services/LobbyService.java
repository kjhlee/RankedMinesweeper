package com.github.kjlee.rankedminesweeper.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.github.kjlee.rankedminesweeper.models.Lobby;
import com.github.kjlee.rankedminesweeper.repository.LobbyRepo;

@Service
public class LobbyService {

    @Autowired
    private LobbyRepo lobbyRepo;

    public Lobby createLobby(String lobbyCode, int gameDuration, Boolean startGame, ArrayList<?> players){
        Lobby newLobby = new Lobby(null, lobbyCode, gameDuration, startGame, players);
        return lobbyRepo.save(newLobby);
    }

    public List<Lobby> getAllLobbies(){
        return lobbyRepo.findAll();
    }

    public Optional<Lobby> getLobbyById(Long id){
        return lobbyRepo.findById(id);
    }

    public Optional<Lobby> updateLobby(Long id, String lobbyCode, int gameDuration, Boolean startGame, ArrayList<?> players){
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
