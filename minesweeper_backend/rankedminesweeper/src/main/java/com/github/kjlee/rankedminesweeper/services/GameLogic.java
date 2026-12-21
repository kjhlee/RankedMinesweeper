package com.github.kjlee.rankedminesweeper.services;

import java.util.ArrayDeque;
import java.util.Deque;

import com.github.kjlee.rankedminesweeper.enums.MineStatus;

/**
 * One minesweeper board for one player
 */
public class GameLogic {
    private final Board board;
    private final Board hiddenBoard;
    private final int safeCells;
    private int revealedCells = 0;
    private boolean firstClick = true;

    public GameLogic(int row, int col, int numMines, long seed) {
        // The board the server needs
        hiddenBoard = new Board(row, col, numMines, seed);

        // The board for the client
        board = new Board(row, col);

        safeCells = row * col - numMines;
    }

    public MineStatus revealCell(int row, int col){
        Cell currCell = hiddenBoard.getGrid()[row][col];
        if (currCell.isMine()){
            return MineStatus.MINE;
        } else {
            return MineStatus.SAFE;
        }
    }

    // Flood-fill reveal: reveals the clicked cell, and keeps spreading through cells with 0 adjacent mines.
    // Uses a queue instead of recursion so large empty areas can't overflow the stack.
    // Returns MINE if the clicked cell was a mine, otherwise SAFE (including clicks that do nothing).
    public MineStatus revealAdjCells(int row, int col){
        int[] dx = { -1, -1, -1, 0, 0, 1, 1, 1 };
        int[] dy = { -1, 0, 1, -1, 1, -1, 0, 1 };

        if (!hiddenBoard.inBounds(row, col)) return MineStatus.SAFE;

        // flagged cells are protected, and revealed cells have nothing left to do
        Cell clicked = board.getGrid()[row][col];
        if (clicked.isRevealed() || clicked.isFlagged()) return MineStatus.SAFE;

        if (firstClick) {
            firstClick = false;
            hiddenBoard.moveMine(row, col);
        }

        if(revealCell(row, col).equals(MineStatus.MINE)){
            return MineStatus.MINE;
        }

        Deque<int[]> toReveal = new ArrayDeque<>();
        toReveal.add(new int[]{ row, col });
        while (!toReveal.isEmpty()) {
            int[] pos = toReveal.poll();
            int r = pos[0], c = pos[1];
            Cell clientCell = board.getGrid()[r][c];
            if (clientCell.isRevealed() || clientCell.isFlagged()) continue;

            Cell hiddenCell = hiddenBoard.getGrid()[r][c];
            clientCell.setRevealed(true);
            clientCell.setAdjacentMineCount(hiddenCell.getAdjacentMineCount());
            revealedCells++;

            // numbered cells are the border of the flood, only spread from empty cells
            if (hiddenCell.getAdjacentMineCount() > 0) continue;
            for(int i = 0; i < dx.length; i++){
                int nr = r + dx[i], nc = c + dy[i];
                if (board.inBounds(nr, nc)) toReveal.add(new int[]{ nr, nc });
            }
        }
        return MineStatus.SAFE;
    }

    // flag / unflag a hidden cell
    public void toggleFlag(int row, int col){
        if (!board.inBounds(row, col)) return;
        Cell cell = board.getGrid()[row][col];
        if (!cell.isRevealed()) cell.setFlagged(!cell.isFlagged());
    }

    // board is cleared once every non-mine cell has been revealed
    public boolean isCleared(){
        return revealedCells == safeCells;
    }

    public int getRevealedCells(){
        return revealedCells;
    }

    // the board that is safe to send to the client (no mine locations)
    public Board getClientBoard(){
        return board;
    }

    // package-private so tests can see the mines, but it never leaves the services package
    Board getHiddenBoard(){
        return hiddenBoard;
    }
}
