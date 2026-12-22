package com.github.kjlee.rankedminesweeper.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.github.kjlee.rankedminesweeper.enums.MineStatus;
import com.github.kjlee.rankedminesweeper.enums.PlayerStatus;

/**
 * A match between players. Everyone plays the same boards (same seeds).
 *
 * Win rules:
 *  1. The first player to get through every board with lives left wins (failed boards still count as played).
 *  2. If everyone else has lost all their lives, the last player left wins.
 *  3. When time runs out, the player with the most boards cleared wins
 *     (ties: more lives left, then more cells revealed on the current board, otherwise a draw).
 *
 * Methods are synchronized because the timer calls timeUp() from another thread.
 */
public class Match {

    // most boards cleared, then most lives, then most progress on the current board
    private static final Comparator<PlayerGame> TIME_UP_RANKING = Comparator
            .comparingInt(PlayerGame::getBoardsCleared)
            .thenComparingInt(PlayerGame::getLives)
            .thenComparingInt(p -> p.getCurrentBoard().getRevealedCells())
            .reversed();

    private final Map<String, PlayerGame> players = new LinkedHashMap<>();
    private boolean over = false;
    // null when the match is over with no winner (a draw)
    private String winner;

    public Match(List<String> playerNames, int numBoards, int rows, int cols, int numMines) {
        if (playerNames.isEmpty()) throw new IllegalArgumentException("A match needs at least one player");
        Random random = new Random();
        List<Long> seeds = new ArrayList<>();
        for (int i = 0; i < numBoards; i++) seeds.add(random.nextLong());

        for (String name : playerNames) {
            if (players.containsKey(name)) throw new IllegalArgumentException("Duplicate player: " + name);
            players.put(name, new PlayerGame(name, seeds, rows, cols, numMines));
        }
    }

    public synchronized MineStatus reveal(String playerName, int row, int col) {
        PlayerGame player = getActivePlayer(playerName);
        MineStatus result = player.reveal(row, col);
        checkForWinner(player);
        return result;
    }

    public synchronized void toggleFlag(String playerName, int row, int col) {
        getActivePlayer(playerName).toggleFlag(row, col);
    }

    // Called by the timer when the match duration runs out
    public synchronized void timeUp() {
        if (over) return;
        over = true;

        List<PlayerGame> alive = players.values().stream()
                .filter(p -> p.getStatus() == PlayerStatus.PLAYING)
                .sorted(TIME_UP_RANKING)
                .toList();
        if (alive.isEmpty()) return;
        if (alive.size() > 1 && TIME_UP_RANKING.compare(alive.get(0), alive.get(1)) == 0) return; // draw
        winner = alive.get(0).getPlayerName();
    }

    // runs after every move by lastMover
    private void checkForWinner(PlayerGame lastMover) {
        if (lastMover.getStatus() == PlayerStatus.FINISHED) {
            endWith(lastMover.getPlayerName());
            return;
        }

        List<PlayerGame> alive = players.values().stream()
                .filter(p -> p.getStatus() == PlayerStatus.PLAYING)
                .toList();
        if (players.size() > 1 && alive.size() == 1) {
            endWith(alive.get(0).getPlayerName());
        } else if (alive.isEmpty()) {
            // only reachable in a solo match: the last player to lose all lives
            endWith(lastMover.getPlayerName());
        }
    }

    private void endWith(String winnerName) {
        over = true;
        winner = winnerName;
    }

    private PlayerGame getActivePlayer(String playerName) {
        if (over) throw new IllegalStateException("Match is over");
        PlayerGame player = players.get(playerName);
        if (player == null) throw new IllegalArgumentException("Unknown player: " + playerName);
        return player;
    }

    public synchronized boolean isOver() { return over; }
    public synchronized String getWinner() { return winner; }
    public PlayerGame getPlayer(String playerName) { return players.get(playerName); }
}
