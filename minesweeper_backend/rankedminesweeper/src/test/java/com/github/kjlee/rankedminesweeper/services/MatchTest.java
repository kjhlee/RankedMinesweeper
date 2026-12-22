package com.github.kjlee.rankedminesweeper.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.github.kjlee.rankedminesweeper.enums.BoardResult;
import com.github.kjlee.rankedminesweeper.enums.MineStatus;
import com.github.kjlee.rankedminesweeper.enums.PlayerStatus;

class MatchTest {

    private static final List<String> TWO_PLAYERS = List.of("KJ", "Meiqi");

    // Clicks every safe cell on the player's current board
    private void clearBoard(Match match, String player) {
        GameLogic board = match.getPlayer(player).getCurrentBoard();
        match.reveal(player, 0, 0); // first click first, it can move a mine
        Board hidden = board.getHiddenBoard();
        for (int r = 0; r < hidden.getRows(); r++)
            for (int c = 0; c < hidden.getCols(); c++) {
                if (match.isOver() || match.getPlayer(player).getCurrentBoard() != board) return;
                if (!hidden.getGrid()[r][c].isMine()) match.reveal(player, r, c);
            }
    }

    // Makes a safe first click, then clicks a mine on the player's current board
    private void hitMine(Match match, String player) {
        while (true) {
            GameLogic board = match.getPlayer(player).getCurrentBoard();
            int[] safe = findCell(board.getHiddenBoard(), false);
            match.reveal(player, safe[0], safe[1]);
            // the first click can occasionally clear the whole board, then try again on the next one
            if (match.getPlayer(player).getCurrentBoard() != board) continue;
            int[] mine = findCell(board.getHiddenBoard(), true);
            assertEquals(MineStatus.MINE, match.reveal(player, mine[0], mine[1]));
            return;
        }
    }

    private int[] findCell(Board board, boolean mine) {
        for (int r = 0; r < board.getRows(); r++)
            for (int c = 0; c < board.getCols(); c++)
                if (board.getGrid()[r][c].isMine() == mine) return new int[]{ r, c };
        throw new IllegalStateException("no matching cell");
    }

    @Test
    void everyPlayerGetsTheSameBoard() {
        Match match = new Match(TWO_PLAYERS, 3, 9, 9, 10);
        Cell[][] kj = match.getPlayer("KJ").getCurrentBoard().getHiddenBoard().getGrid();
        Cell[][] meiqi = match.getPlayer("Meiqi").getCurrentBoard().getHiddenBoard().getGrid();
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                assertEquals(kj[r][c].isMine(), meiqi[r][c].isMine());
    }

    @Test
    void firstClickIsNeverAMine() {
        // 20 mines on 25 cells, so the center is a mine most of the time before the first click
        for (long seed = 0; seed < 2000; seed++) {
            GameLogic board = new GameLogic(5, 5, 20, seed);
            assertEquals(MineStatus.SAFE, board.revealAdjCells(2, 2), "seed " + seed);
        }
    }

    @Test
    void floodFillRevealsWholeEmptyBoard() {
        GameLogic board = new GameLogic(300, 300, 0, 1L);
        board.revealAdjCells(0, 0);
        assertEquals(300 * 300, board.getRevealedCells());
        assertTrue(board.isCleared());
    }

    @Test
    void flaggedCellCannotBeRevealed() {
        GameLogic board = new GameLogic(9, 9, 10, 1L);
        board.toggleFlag(4, 4);
        board.revealAdjCells(4, 4);
        assertFalse(board.getClientBoard().getGrid()[4][4].isRevealed());
    }

    @Test
    void hittingAMineCostsALifeAndSkipsTheBoard() {
        Match match = new Match(TWO_PLAYERS, 3, 9, 9, 10);
        hitMine(match, "KJ");
        PlayerGame kj = match.getPlayer("KJ");
        assertEquals(PlayerGame.STARTING_LIVES - 1, kj.getLives());
        assertEquals(1, kj.getBoardIndex());
        assertEquals(0, kj.getBoardsCleared());
        assertEquals(1, kj.getBoardsFailed());
        assertEquals(List.of(BoardResult.FAILED), kj.getBoardResults());
        assertFalse(match.isOver());
    }

    @Test
    void finishingWithAFailedBoardStillWins() {
        Match match = new Match(TWO_PLAYERS, 3, 9, 9, 10);
        clearBoard(match, "KJ");
        hitMine(match, "KJ");
        clearBoard(match, "KJ");
        PlayerGame kj = match.getPlayer("KJ");
        assertEquals(List.of(BoardResult.CLEARED, BoardResult.FAILED, BoardResult.CLEARED), kj.getBoardResults());
        assertEquals(PlayerStatus.FINISHED, kj.getStatus());
        assertEquals("KJ", match.getWinner());
    }

    @Test
    void lastPlayerStandingWins() {
        Match match = new Match(TWO_PLAYERS, 5, 9, 9, 10);
        hitMine(match, "KJ");
        hitMine(match, "KJ");
        hitMine(match, "KJ");
        assertEquals(PlayerStatus.ELIMINATED, match.getPlayer("KJ").getStatus());
        assertTrue(match.isOver());
        assertEquals("Meiqi", match.getWinner());
    }

    @Test
    void firstToFinishAllBoardsWins() {
        Match match = new Match(TWO_PLAYERS, 3, 9, 9, 10);
        clearBoard(match, "Meiqi");
        clearBoard(match, "KJ");
        clearBoard(match, "KJ");
        assertFalse(match.isOver());

        clearBoard(match, "KJ");
        assertTrue(match.isOver());
        assertEquals("KJ", match.getWinner());
        assertEquals(3, match.getPlayer("KJ").getBoardsCleared());
    }

    @Test
    void timeUpMostBoardsClearedWins() {
        Match match = new Match(List.of("KJ", "Meiqi", "Bob"), 5, 9, 9, 10);
        clearBoard(match, "KJ");
        clearBoard(match, "Meiqi");
        clearBoard(match, "Meiqi");
        hitMine(match, "Bob");
        match.timeUp();
        assertTrue(match.isOver());
        assertEquals("Meiqi", match.getWinner());
    }

    @Test
    void timeUpWithSameProgressIsADraw() {
        Match match = new Match(TWO_PLAYERS, 5, 9, 9, 10);
        match.timeUp();
        assertTrue(match.isOver());
        assertNull(match.getWinner());
    }

    @Test
    void movesAfterMatchEndAreRejected() {
        Match match = new Match(TWO_PLAYERS, 3, 9, 9, 10);
        match.timeUp();
        assertThrows(IllegalStateException.class, () -> match.reveal("KJ", 0, 0));
    }

    @Test
    void tooManyMinesIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3, 9));
    }
}
