package com.github.kjlee.rankedminesweeper.controller;

import com.github.kjlee.rankedminesweeper.models.Lobby;
import com.github.kjlee.rankedminesweeper.services.LobbyService;
import com.github.kjlee.rankedminesweeper.DTOs.LobbyDTO;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestController
@RequestMapping("/lobby")
public class LobbyController {
    
    @Autowired
    private LobbyService lobbyService;
    
    @PostMapping(value = "/create")
    public ResponseEntity<?> createLobby(@RequestBody LobbyDTO lobby){
        try {
            Lobby newLobby = lobbyService.createLobby(lobby.getLobbyCode(), lobby.getGameDuration(), lobby.getStartGame(), lobby.getPlayers());
            return ResponseEntity.ok(newLobby);
        } catch (Exception e) {
            return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(e.getMessage());
        }
    }

    @GetMapping(value = "/allLobbies")
    public ResponseEntity<?> getAllLobbies(){
        try {
            List<Lobby> allLobbies= lobbyService.getAllLobbies();
            return ResponseEntity.status(HttpStatus.OK).body(allLobbies);
        } catch (Exception e) {
            return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(e.getMessage());
        }
    }

    @GetMapping(value = "/{lobbyid}")
    public ResponseEntity<?> getLobbyById(@PathVariable Long lobbyid){
        try {
            return ResponseEntity.status(HttpStatus.OK).body(lobbyService.getLobbyById(lobbyid));
        } catch (Exception e) { 
            return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(e.getMessage());
        }
    }

    @DeleteMapping(value = "/{lobbyid}")
    public ResponseEntity<?> deleteLobby(@PathVariable Long lobbyid){
        try {
            lobbyService.deleteLobby(lobbyid);
            return ResponseEntity.status(HttpStatus.OK).body("Lobby: " + lobbyid + "");
        } catch (Exception e) {
            return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(e.getMessage());
        }
    }



}
