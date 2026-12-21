package com.github.kjlee.rankedminesweeper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.github.kjlee.rankedminesweeper.services.Board;

@SpringBootApplication
public class RankedminesweeperApplication {

	public static void main(String[] args) {
		SpringApplication.run(RankedminesweeperApplication.class, args);

		Board board = new Board(10, 10, 3);
		board.printGrid();
	}

}
