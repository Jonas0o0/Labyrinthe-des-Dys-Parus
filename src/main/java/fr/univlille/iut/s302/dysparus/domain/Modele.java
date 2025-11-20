package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.ui.javafx.View;

public interface Modele {
    void setCurrent(Maze maze);
    Maze getCurrentMaze();
    void move(Direction direction);
    public int getScore();
    public Player getPlayer();
    public void nextMaze();
}
