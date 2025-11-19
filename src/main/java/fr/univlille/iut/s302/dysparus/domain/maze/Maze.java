package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;

import java.util.Map;

public interface Maze {
    boolean isFinish();
    boolean isCompleted();
    String getView();
    void setView(String view);
    void setFinish(boolean finish);
    void setMazecomplet(boolean mazecomplet);
    Difficulty getDifficulty();
    void clearEnd();
    String save();
    boolean isWall(int x, int y);
    void mark(int x, int y);
    boolean isMarked(int x, int y);
    int getHeight();
    int getWidth();
    Cell getCell(int row, int col);
    int[] getStart();
    int[] getEnd();
    Cell[][] getGrid();
    String getType();
    boolean isEnd(int[] position);
}
