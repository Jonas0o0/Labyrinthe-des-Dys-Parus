package tp2;

public class Cellule {
    private int x;
    private int y;

    Cellule(int x, int y){
        this.x = x;
        this.y = y;
    }

    Cellule(int[] t){
        this(t[0], t[1]);
    }

    int[] toArray(){
        return new int[]{x, y};
    }

    // Méthode equals pour comparer avec un tableau
    public boolean equals(int[] other){
        return this.x == other[0] && this.y == other[1];
    }

    // Méthode equals pour comparer avec une autre Cellule
    public boolean equals(Cellule other){
        if (other == null) return false;
        return this.x == other.x && this.y == other.y;
    }

    // Accesseurs
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
