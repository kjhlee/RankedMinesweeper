package com.github.kjlee.rankedminesweeper.services;

import java.util.Random;

public class Board {

    private final int rows;
    private final int cols;
    private final Cell[][] grid;

    public Board(int rows, int cols){
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid[r][c] = new Cell();
    }

    public Board(int rows, int cols, int numMines) {
        this(rows, cols, numMines, new Random());
    }

    // Same seed -> same mine layout, so every player in a match can get identical boards
    public Board(int rows, int cols, int numMines, long seed) {
        this(rows, cols, numMines, new Random(seed));
    }

    private Board(int rows, int cols, int numMines, Random random) {
        this(rows, cols);
        generateMines(numMines, random);
        adjMineCount();
    }

    public void generateMines(int numMines, Random random) {
        // at least one safe cell is required, otherwise the placement loop never ends
        if (numMines < 0 || numMines >= rows * cols)
            throw new IllegalArgumentException("numMines must be between 0 and " + (rows * cols - 1));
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
        for (Cell[] row : grid)
            for (Cell cell : row)
                cell.adjacentMineCount = 0;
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

    // Safe first click: moves the mine at (r, c) to the first free cell scanning from the top-left,
    // so players who make the same first click still end up with the same board
    public void moveMine(int r, int c) {
        if (!grid[r][c].isMine) return;
        for (int nr = 0; nr < rows; nr++)
            for (int nc = 0; nc < cols; nc++) {
                if (grid[nr][nc].isMine || (nr == r && nc == c)) continue;
                grid[nr][nc].isMine = true;
                grid[r][c].isMine = false;
                adjMineCount();
                return;
            }
    }

    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
}
