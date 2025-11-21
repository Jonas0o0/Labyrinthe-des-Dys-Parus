package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;

import java.util.*;

/**
 * Représente un labyrinthe parfait.
 * Un labyrinthe parfait est un labyrinthe qui ne contient aucune boucle
 * et où il existe un et un seul chemin entre deux cellules quelconques.
 */
public class PerfectMaze extends AbstractMaze {

    public PerfectMaze(int a, int b, Difficulty difficulty, String view) {
        super(a, b, difficulty, view, true);
    }

    public PerfectMaze(int a, int b, Difficulty difficulty, String view, boolean generate) {
        super(a, b, difficulty, view, generate);
    }

    /**
     * Génère la structure du labyrinthe parfait.
     */
    @Override
    public void generate() {
        generatePerfectMaze(this.grid.length, this.grid[0].length);
    }

    /**
     * Algorithme de génération d'un labyrinthe parfait.
     * Utilise une version randomisée de la recherche en profondeur (Depth-First Search)
     * pour "creuser" des chemins dans une grille pleine de murs.
     * @param width la largeur de la grille.
     * @param height la hauteur de la grille.
     */
    private void generatePerfectMaze(int width, int height) {
        if (width < 5) width = 5 - 1;
        if (height < 5) height = 5;
        grid = new Cell[height][width];
        this.marked = new boolean[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                grid[r][c] = Cell.Wall;
            }
        }
        int sr = 1, sc = 1;
        boolean[][] visited = new boolean[height][width];
        Deque<int[]> stack = new ArrayDeque<>();
        grid[sr][sc] = Cell.Empty;
        visited[sr][sc] = true;
        stack.push(new int[]{sr, sc});
        int[][] dirs = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            int r = cur[0];
            int c = cur[1];
            List<int[]> neighbors = new ArrayList<>();
            for (int[] d : dirs) {
                int nr = r + d[0], nc = c + d[1];
                if (nr >= 1 && nr <= height - 2 && nc >= 1 && nc <= width - 2 && !visited[nr][nc]) {
                    neighbors.add(new int[]{nr, nc});
                }
            }
            if (!neighbors.isEmpty()) {
                int[] next = neighbors.get(rand.nextInt(neighbors.size()));
                int nr = next[0], nc = next[1];
                int wr = r + (nr - r) / 2;
                int wc = c + (nc - c) / 2;
                grid[wr][wc] = Cell.Empty;
                grid[nr][nc] = Cell.Empty;
                visited[nr][nc] = true;
                stack.push(new int[]{nr, nc});
            } else {
                stack.pop();
            }
        }
        grid[1][1] = Cell.Start;
        start = new int[]{1, 1};
        grid[height - 1][width-1] = Cell.End;
        this.placeEndViaABR();
    }


    @Override
    public String getType() {
        return "PerfectMaze";
    }
}