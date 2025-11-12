package fr.univlille.iut.s302.dysparus.domain;

public class Coop extends AbstractModele<Coop>{
    Player[] player;


    public void setPlayer(Player[] player) {
        this.player = player;
    }

    public void setPlayer(Player player, int n) {
        this.player[n] = player;
    }

    public Player[] getPlayer() {
        return player;
    }

    @Override
    protected Coop getThis() {
        return this;
    }

    @Override
    public void setCurrent(Maze maze) {

    }

    @Override
    public Maze getCurrentMaze() {
        return null;
    }

    @Override
    public void move(Direction direction) {

    }
}
