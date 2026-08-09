package com.github.kjlee.rankedminesweeper.services;

import java.util.Random;

public class Board {

    private final int rows;
    private final int cols;
    private final Cell[][] grid;

    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid[r][c] = new Cell();
    }

    public void generateMines(int numMines) {
        Random random = new Random();
        int placed = 0;
        while (placed < numMines) {
            int r = random.nextInt(rows);
            int c = random.nextInt(cols);
            if (!grid[r][c].isMine) {
                grid[r][c].isMine = true;
                placed++;
            }
        }
    }

    public void adjMineCount() {
        int[] offsets = {-1, 0, 1};
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!grid[r][c].isMine) continue;
                for (int dr : offsets)
                    for (int dc : offsets) {
                        if (dr == 0 && dc == 0) continue;
                        int nr = r + dr, nc = c + dc;
                        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !grid[nr][nc].isMine)
                            grid[nr][nc].adjacentMineCount++;
                    }
            }
        }
    }

    public Cell[][] getGrid() {
        return grid;
    }

    public void printGrid() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c].isMine)
                    System.out.print(" * ");
                else
                    System.out.print(" " + grid[r][c].adjacentMineCount + " ");
            }
            System.out.println();
        }
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
}
