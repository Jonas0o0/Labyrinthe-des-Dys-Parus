package fr.univlille.iut.s302.dysparus.domain;

public enum Cell {
    Start, End, Wall, Empty, Player;

    private boolean marked = false;

    public boolean getMarked() {
        return marked;
    }

    public void setMarked(boolean marked) {
        this.marked = marked;
    }
}
