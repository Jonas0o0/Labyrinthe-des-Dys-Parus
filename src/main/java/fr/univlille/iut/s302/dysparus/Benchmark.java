package fr.univlille.iut.s302.dysparus;

import fr.univlille.iut.s302.dysparus.domain.Difficulty;
import fr.univlille.iut.s302.dysparus.domain.maze.PerfectMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.RandomMaze;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Random;

public class Benchmark {

    private static final Random rand = new Random();

    public static void main(String[] args) {
        System.out.println("### Benchmark de Génération de Labyrinthes ###");

        benchmarkRandomMazes();
        benchmarkPerfectMazes();
    }

    public static void benchmarkRandomMazes() {
        System.out.println("\n--- 1. Labyrinthes Aléatoires ---");
        System.out.println("Taille (n, 2n) | % Murs | Temps de génération (ms)");
        System.out.println("----------------|--------|--------------------------");

        int[] sizes = {10, 50, 100, 200, 400};
        double[] wallPercentages = {0.20, 0.30, 0.50};

        for (int n : sizes) {
            int height = n;
            int width = n * 2;
            for (double perc : wallPercentages) {
                // On ne passe pas par le constructeur qui génère, pour un timing précis.
                RandomMaze maze = new RandomMaze(height, width, Difficulty.Normal, null, perc, false);
                
                long startTime = System.nanoTime();
                maze.generate(); // On mesure uniquement la génération
                long endTime = System.nanoTime();
                
                long duration = (endTime - startTime) / 1_000_000; // en millisecondes
                System.out.printf("%s | %s | %d\n", 
                    "(" + height + "," + width + ")", 
                    (int)(perc * 100) + "%", 
                    duration);
            }
        }
    }

    public static void benchmarkPerfectMazes() {
        System.out.println("\n--- 2. Labyrinthes Parfaits ---");
        System.out.println("Comparaison entre la structure Cell[][] (projet) et boolean[][] (TP2)");
        
        System.out.println("\n--- 2.1. Structure Actuelle (Cell[][]) ---");
        System.out.println("Taille (n, 2n) | Temps de génération (ms)");
        System.out.println("----------------|--------------------------");

        int[] sizes = {10, 50, 100, 200, 400};

        for (int n : sizes) {
            int height = n;
            int width = n * 2;
            
            PerfectMaze maze = new PerfectMaze(height, width, Difficulty.Normal, null, false);

            long startTime = System.nanoTime();
            maze.generate();
            long endTime = System.nanoTime();

            long duration = (endTime - startTime) / 1_000_000;
            System.out.printf("%s | %d\n", 
                "(" + height + "," + width + ")", 
                duration);
        }

        System.out.println("\n--- 2.2. Structure Suggérée (boolean[][]) ---");
        System.out.println("Taille (n, 2n) | Temps de génération (ms)");
        System.out.println("----------------|--------------------------");

        for (int n : sizes) {
            int height = n;
            int width = n * 2;
            
            long startTime = System.nanoTime();
            generatePerfectMazeWithBooleans(width, height);
            long endTime = System.nanoTime();

            long duration = (endTime - startTime) / 1_000_000;
            System.out.printf("%s | %d\n", 
                "(" + height + "," + width + ")", 
                duration);
        }
        
        System.out.println("\n--- 2.3. Conclusion ---");
        System.out.println("L'algorithme de génération de labyrinthe parfait est de complexité O(N*M) où N et M sont les dimensions du labyrinthe, car chaque cellule est visitée une seule fois.");
        System.out.println("La version avec des tableaux de booléens (`boolean[][]`) est attendue comme étant plus rapide. En effet, `Cell[][]` manipule des objets (avec l'overhead du boxing/unboxing et des références mémoire), tandis que `boolean[][]` utilise des types primitifs, beaucoup plus légers et rapides à manipuler pour la JVM.");
        System.out.println("Les résultats des benchmarks devraient confirmer que les opérations sur les tableaux de primitifs sont significativement plus performantes.");
    }
    
    /**
     * Implémentation de l'algorithme de génération de labyrinthe parfait avec
     * une structure de données simple (un seul tableau 2D de booléens).
     * true = passage, false = mur.
     */
    public static boolean[][] generatePerfectMazeWithBooleans(int width, int height) {
        boolean[][] maze = new boolean[height][width]; // Initialisé à false (mur)

        Deque<int[]> stack = new ArrayDeque<>();
        int[] startPos = {1, 1};
        
        maze[startPos[0]][startPos[1]] = true; // Passage
        stack.push(startPos);

        int[][] dirs = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};

        while (!stack.isEmpty()) {
            int[] current = stack.peek();
            int r = current[0];
            int c = current[1];

            List<int[]> neighbors = new ArrayList<>();
            for (int[] dir : dirs) {
                int nr = r + dir[0];
                int nc = c + dir[1];
                if (nr > 0 && nr < height - 1 && nc > 0 && nc < width - 1 && !maze[nr][nc]) {
                    neighbors.add(new int[]{nr, nc, (nr-r)/2, (nc-c)/2});
                }
            }

            if (!neighbors.isEmpty()) {
                Collections.shuffle(neighbors, rand);
                int[] next = neighbors.get(0);
                int nr = next[0];
                int nc = next[1];
                int wallR = r + next[2];
                int wallC = c + next[3];
                
                maze[nr][nc] = true;
                maze[wallR][wallC] = true;
                stack.push(new int[]{nr, nc});

            } else {
                stack.pop();
            }
        }
        return maze;
    }
}
