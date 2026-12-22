package com.github.kjlee.rankedminesweeper.controller;

import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.kjlee.rankedminesweeper.services.TimerService;
import com.github.kjlee.rankedminesweeper.enums.Difficulty;
import com.github.kjlee.rankedminesweeper.models.Lobby;
import com.github.kjlee.rankedminesweeper.services.LobbyService;

@RestController
@RequestMapping("/")
public class TestingController {

    @Autowired
    private TimerService timerService;

    @Autowired
    private LobbyService lobbyService;

    @GetMapping("/timerService")
    public void testTimerService(){
        timerService.countdownService(10, () -> System.out.println("Timer done"));
    }

    @GetMapping("/LobbyService")
    public void testCreatLobbyService(){
        ArrayList<String> players = new ArrayList<String>();
        players.add("KJ");
        players.add("Meiqi");
        Lobby currLobby = lobbyService.createLobby("1234", 10, false, players, Difficulty.EASY, 3);
        System.out.println(currLobby.toString());
    }

}
