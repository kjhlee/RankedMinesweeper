package com.github.kjlee.rankedminesweeper.services;

import java.time.LocalTime;
import java.util.Timer;
import java.util.TimerTask;

import org.springframework.stereotype.Service;
/**
 * Timer Service to correctly match up times across multiple games
 * 
 * @author kj.lee
 * @since 1.0.0
 */

@Service    
public class TimerService {

    // When game starts this countdown will activate
    public void countdownService(int seconds){
        LocalTime endGameTime = LocalTime.now().plusSeconds(seconds);
        Timer timer = new Timer();
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run(){
                if (LocalTime.now().isAfter(endGameTime)) {
                    timer.cancel();
                    // TODO: trigger end-game logic here
                }
            }
        };
        timer.scheduleAtFixedRate(timerTask, 0, 1000);
    }

}
