package com.github.kjlee.rankedminesweeper.enums;

public enum Difficulty {
    EASY(9, 9, 10),
    MEDIUM(16, 16, 40),
    HARD(16, 30, 99);

    private final int rows;
    private final int cols;
    private final int numMines;

    Difficulty(int rows, int cols, int numMines){
        this.rows = rows;
        this.cols = cols;
        this.numMines = numMines;
    }

    public int getRows() { return this.rows; }
    public int getCols() { return this.cols; }
    public int getNumMines() { return numMines; }
}
