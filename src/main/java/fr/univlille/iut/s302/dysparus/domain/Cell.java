package fr.univlille.iut.s302.dysparus.domain;

public enum Cell {

    Empty(0), Wall(1), Start(2), End(4);

    private final int ID;

    Cell(int id){
        this.ID = id;
    }

    public int getID(){return this.ID;}

    public static Cell fromId(int id) {
        for (Cell c : values()) {
            if (c.getID() == id) {
                return c;
            }
        }
        throw new IllegalArgumentException("Aucune cellule avec l'id " + id+" :/ ");
    }

    private boolean marked = false;

    public boolean getMarked() {
        return marked;
    }

    public void setMarked(boolean marked) {
        this.marked = marked;
    }


}
