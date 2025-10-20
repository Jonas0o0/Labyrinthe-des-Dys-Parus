package fr.univlille.iut.s302.dysparus.domain;

public enum Direction {
    HAUT(new int[]{0, -1}),
    GAUCHE(new int[]{-1, 0}),
    BAS(new int[]{0, 1}),
    DROITE(new int[]{1, 0});

    private final int[] dir;

    // Constructeur
    Direction(int[] dir) {
        this.dir = dir;
    }

    // Méthode pour récupérer le tableau
    public int[] getDir() {
        return dir;
    }
}
