package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;

import java.util.Random;

import static java.lang.Math.max;

public class RandomMaze extends AbstractMaze {

    private double wallPercentage;

    public RandomMaze(int a, int b, Difficulty difficulty, String view, double wallPercentage) {
        this(a, b, difficulty, view, wallPercentage, System.currentTimeMillis(), true);
    }

    public RandomMaze(int a, int b, Difficulty difficulty, String view, double wallPercentage, long seed) {
        this(a, b, difficulty, view, wallPercentage, seed, true);
    }

    public RandomMaze(int a, int b, Difficulty difficulty, String view, double wallPercentage, long seed, boolean generate) {
        super(a, b, difficulty, view, seed, generate);
        this.wallPercentage = wallPercentage;
    }

    @Override
    public void generate() {
        generateRandomMaze(this.grid.length, this.grid[0].length, this.wallPercentage);
    }

    private void generateRandomMaze(int width, int height, double wallPercentage) {
        if (width < 3) width = 3;
        if (height < 3) height = 3;
        final int MAX_ATTEMPTS = 200;
        int attempts = 0;

        int sr = Math.min(1, height - 2);
        int sc = Math.min(1, width - 2);
        int er = max(1, height - 2);
        int ec = max(1, width - 2);

        boolean foundPath = false;
        while (attempts++ < MAX_ATTEMPTS) {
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
            this.placeEndViaABR();
            if (isPath(start, end)) {
                foundPath = true;
                break;
            }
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
    public String getType() {
        return "RandomMaze";
    }
}
