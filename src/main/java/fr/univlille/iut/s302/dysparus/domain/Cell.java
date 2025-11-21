package fr.univlille.iut.s302.dysparus.domain;

public enum Cell {

    Empty(0), Wall(1), Start(2), End(4), Lever(5), LockedDoor(6), Start2(3);

    private final int ID;

    Cell(int id){
        this.ID = id;
    }

    public int getID(){
        return this.ID;
    }

    public static Cell fromId(int id) {
        for (Cell c : values()) {
            if (c.getID() == id) {
                return c;
            }
        }
        throw new IllegalArgumentException("Aucune cellule avec l'id " + id+" :/ ");
    }

}

