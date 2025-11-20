package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;

public class TestMaze extends AbstractMaze {

    public TestMaze(int a, int b, Difficulty difficulty, String view) {
        super(a, b, difficulty, view);
    }

    public void setGrid(Cell[][] grid) {
        this.grid = grid;
    }

    public void setStart(int[] start) {
        this.start = start;
    }

    public void setEnd(int[] end) {
        this.end = end;
    }

    @Override
    public void generate() {
        // Do nothing
    }

    @Override
    public String getType() {
        return "TestMaze";
    }
}
