package com.github.kjlee.rankedminesweeper.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.github.kjlee.rankedminesweeper.models.Lobby;

public interface LobbyRepo extends JpaRepository<Lobby, Long>{
    
}
