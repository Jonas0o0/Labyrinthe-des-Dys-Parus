package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;

import static java.lang.Math.max;

/**
 * Représente un labyrinthe généré de manière aléatoire.
 * La structure est créée en plaçant des murs selon un pourcentage donné.
 * L'algorithme s'assure ensuite qu'un chemin existe entre le départ et l'arrivée,
 * et en "creuse" un si ce n'est pas le cas.
 */
public class RandomMaze extends AbstractMaze {
    private double wallPercentage;

    public RandomMaze(int a, int b, Difficulty difficulty, String view, double wallPercentage) {
        super(a, b, difficulty, view, false);
        this.wallPercentage = wallPercentage;
        generate();
    }

    public RandomMaze(int a, int b, Difficulty difficulty, String view, double wallPercentage, boolean generate) {
        super(a, b, difficulty, view, false);
        this.wallPercentage = wallPercentage;
        if (generate) generate();
    }

    /**
     * Génère la structure du labyrinthe aléatoire.
     */
    @Override
    public void generate() {
        generateRandomMaze(this.grid[0].length, this.grid.length, this.wallPercentage);
    }

    /**
     * Algorithme de génération d'un labyrinthe aléatoire.
     * 1. Remplit la grille avec des murs en fonction du pourcentage `wp`.
     * 2. Place le départ et l'arrivée.
     * 3. Vérifie s'il existe un chemin entre les deux.
     * 4. Si aucun chemin n'existe, il en crée un de force avec {@link #carveGuaranteedPath(int[], int[])}.
     * @param width la largeur de la grille.
     * @param height la hauteur de la grille.
     * @param wp le pourcentage de murs à placer.
     */
    private void generateRandomMaze(int width, int height, double wp) {
        if (width < 3) width = 3;
        if (height < 3) height = 3;
        int sr = Math.min(1, height - 2);
        int sc = Math.min(1, width - 2);
        int er = max(1, height - 2);
        int ec = max(1, width - 2);
        boolean foundPath = false;
        this.grid = new Cell[height][width];
        this.marked = new boolean[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (r == 0 || c == 0 || r == height - 1 || c == width - 1) {
                    grid[r][c] = Cell.Wall;
                } else {
                    grid[r][c] = rand.nextDouble() < wallPercentage ? Cell.Wall : Cell.Empty;
                }
            }
        }
        this.grid[sr][sc] = Cell.Start;
        this.start = new int[]{sr, sc};
        this.grid[er][ec] = Cell.End;
        this.end = new int[]{er, ec};
        this.placeEndViaABR();
        if (isPath(start, end)) {
            foundPath = true;
        }
        if (!foundPath) {
            if (grid == null || grid.length != height || grid[0].length != width) {
                grid = new Cell[height][width];
                this.marked = new boolean[height][width];
                for (int r = 0; r < height; r++) {
                    for (int c = 0; c < width; c++) {
                        grid[r][c] = Cell.Wall;
                    }
                }
            }
            grid[sr][sc] = Cell.Start;
            start = new int[]{sr, sc};
            grid[er][ec] = Cell.End;
            this.placeEndViaABR();
            carveGuaranteedPath(start, end);
        }
    }

    @Override
    public String getType() { return "RandomMaze"; }
}