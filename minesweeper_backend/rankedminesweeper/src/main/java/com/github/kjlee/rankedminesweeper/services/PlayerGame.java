package com.github.kjlee.rankedminesweeper.services;

import java.util.ArrayList;
import java.util.List;

import com.github.kjlee.rankedminesweeper.enums.BoardResult;
import com.github.kjlee.rankedminesweeper.enums.MineStatus;
import com.github.kjlee.rankedminesweeper.enums.PlayerStatus;

/**
 * One player's progress through the boards of a match
 */
public class PlayerGame {
    public static final int STARTING_LIVES = 3;

    private final String playerName;
    private final List<Long> boardSeeds;
    private final int rows;
    private final int cols;
    private final int numMines;

    private GameLogic currentBoard;
    private int boardIndex = 0;
    private int boardsCleared = 0;
    private int lives = STARTING_LIVES;
    private PlayerStatus status = PlayerStatus.PLAYING;
    // result of each board played so far, in order
    private final List<BoardResult> boardResults = new ArrayList<>();

    public PlayerGame(String playerName, List<Long> boardSeeds, int rows, int cols, int numMines) {
        if (boardSeeds.isEmpty()) throw new IllegalArgumentException("A match needs at least one board");
        this.playerName = playerName;
        this.boardSeeds = List.copyOf(boardSeeds);
        this.rows = rows;
        this.cols = cols;
        this.numMines = numMines;
        this.currentBoard = new GameLogic(rows, cols, numMines, this.boardSeeds.get(0));
    }

    // Hitting a mine costs a life and the board counts as failed, clearing a board counts as cleared.
    // Either way the player moves on to the next board.
    public MineStatus reveal(int row, int col) {
        if (status != PlayerStatus.PLAYING) throw new IllegalStateException(playerName + " is no longer playing");

        MineStatus result = currentBoard.revealAdjCells(row, col);
        if (result == MineStatus.MINE) {
            lives--;
            boardResults.add(BoardResult.FAILED);
            if (lives == 0) {
                status = PlayerStatus.ELIMINATED;
                return result;
            }
            nextBoard();
        } else if (currentBoard.isCleared()) {
            boardsCleared++;
            boardResults.add(BoardResult.CLEARED);
            nextBoard();
        }
        return result;
    }

    public void toggleFlag(int row, int col) {
        if (status != PlayerStatus.PLAYING) throw new IllegalStateException(playerName + " is no longer playing");
        currentBoard.toggleFlag(row, col);
    }

    private void nextBoard() {
        boardIndex++;
        if (boardIndex == boardSeeds.size()) {
            status = PlayerStatus.FINISHED;
            return;
        }
        currentBoard = new GameLogic(rows, cols, numMines, boardSeeds.get(boardIndex));
    }

    public String getPlayerName() { return playerName; }
    public GameLogic getCurrentBoard() { return currentBoard; }
    public int getBoardIndex() { return boardIndex; }
    public int getBoardsCleared() { return boardsCleared; }
    public int getBoardsFailed() { return boardResults.size() - boardsCleared; }
    public List<BoardResult> getBoardResults() { return List.copyOf(boardResults); }
    public int getLives() { return lives; }
    public PlayerStatus getStatus() { return status; }
}
