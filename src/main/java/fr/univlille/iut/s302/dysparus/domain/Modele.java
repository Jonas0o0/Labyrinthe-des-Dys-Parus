package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.ui.javafx.View;

public interface Modele {
    void setPlayer(Player player);
    Player getPlayer();
    Maze getMazeLibre();
    void setCurrent(Maze maze);
    Maze getCurrentMaze();
    boolean isCompleted();
    void complete();
    void move(Direction direction);
}
