package fr.univlille.iut.s302.dysparus.domain;

public interface Modele {
    void setPlayer();
    Player getPlayer();
    void notifyAbobserver();
    void removeAboObserver();
    void addAboObserver();
    void setCurrentMaze();
    Maze getMazeLibre();
    void setCurrent();
    Maze getCurrentMaze();
    boolean isfinish();
    void finish();
    void move();
}
