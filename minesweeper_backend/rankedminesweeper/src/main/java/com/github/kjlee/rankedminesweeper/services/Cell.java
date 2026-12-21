package com.github.kjlee.rankedminesweeper.services;

import lombok.Data;

@Data
public class Cell {
    public boolean isMine;
    public boolean revealed;
    public boolean flagged;
    public int adjacentMineCount;
    
    public Cell() {
        this.isMine = false;
        this.revealed = false;
        this.flagged = false;
        this.adjacentMineCount = 0;
    }
}
