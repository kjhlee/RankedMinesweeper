package com.github.kjlee.rankedminesweeper.services;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
/**
 * Timer Service to correctly match up times across multiple games
 *
 * @author kj.lee
 * @since 1.0.0
 */

@Service
public class TimerService {

    // One shared scheduler for every game, instead of a new Timer thread per game
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    // When game starts this countdown will activate, onTimeUp runs when it ends (e.g. match::timeUp)
    // Returns the scheduled task so the game can cancel it if it ends early
    public ScheduledFuture<?> countdownService(int seconds, Runnable onTimeUp){
        return scheduler.schedule(onTimeUp, seconds, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void shutdown(){
        scheduler.shutdownNow();
    }

}
