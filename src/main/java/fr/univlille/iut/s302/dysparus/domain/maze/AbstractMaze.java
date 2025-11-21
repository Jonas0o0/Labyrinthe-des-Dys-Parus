package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;
import fr.univlille.iut.s302.dysparus.domain.Direction;

import java.util.*;

import static java.lang.Math.max;

/**
 * Classe abstraite de base pour tous les types de labyrinthes.
 * Fournit les fonctionnalités communes telles que la grille, les points de départ et d'arrivée,
 * la gestion de la difficulté, la persistance, et les mécanismes de brouillard de guerre.
 */
public abstract class AbstractMaze implements Maze {
    protected boolean finish = false;
    protected boolean mazecomplet =false;
    protected boolean[][] marked;
    protected Cell[][] grid;
    protected Difficulty difficulty;
    protected int[] start;
    protected int[] end;
    protected String view;
    protected Random rand;
    protected int[] start2ndPlayer;
    protected Map<String, Integer> leverDoorColors;
    protected Map<String,int[]> leverToDoor;
    protected Map<String,Boolean> doorLocked;
    protected String posKey(int row, int col) {
        return row + "," + col;
    }

    /**
     * Constructeur principal pour initialiser un labyrinthe avec tous ses attributs.
     * @param grid la grille du labyrinthe.
     * @param difficulty la difficulté.
     * @param start les coordonnées du point de départ.
     * @param end les coordonnées du point d'arrivée.
     * @param complet true si le labyrinthe est déjà terminé.
     * @param view le type de vue associé.
     */
    public AbstractMaze(Cell[][] grid, Difficulty difficulty, int [] start, int[] end, boolean complet,String view) {
        this.grid = grid;
        this.difficulty = difficulty;
        this.start = start;
        this.end = end;
        this.mazecomplet = complet;
        this.view=view;
        this.leverDoorColors = new HashMap<>();
        this.leverToDoor=new HashMap<>();
        this.doorLocked=new HashMap<>();
        this.rand = new Random();
        clearMarks();
    }

    /**
     * Réinitialise le tableau des cellules marquées (brouillard de guerre).
     */
    protected void clearMarks() {
        if (grid != null && grid.length > 0 && grid[0].length > 0) {
            this.marked = new boolean[grid.length][grid[0].length];
        } else {
            this.marked = new boolean[0][0];
        }
    }

    public AbstractMaze(Cell[][] grid, Difficulty difficult, int[] start, int[] end,String view) {
        this(grid,difficult,start,end,false,view);
    }

    /**
     * Constructeur pour générer un nouveau labyrinthe d'une taille donnée.
     * @param a la hauteur de la grille.
     * @param b la largeur de la grille.
     * @param difficulty la difficulté.
     * @param view le type de vue.
     * @param generate si true, appelle la méthode {@link #generate()} pour peupler la grille.
     */
    public AbstractMaze(int a, int b, Difficulty difficulty,String view, boolean generate) {
        this.grid = new Cell[a][b];
        this.difficulty = difficulty;
        this.view=view;
        this.marked = new boolean[a][b];
        this.leverDoorColors = new HashMap<>();
        this.leverToDoor=new HashMap<>();
        this.doorLocked=new HashMap<>();
        this.rand = new Random();
        clearMarks();
        if (generate) {
            generate();
        }
    }

    public AbstractMaze(int a, int b, Difficulty difficulty,String view) {
        this(a, b, difficulty, view, true);
    }
    public AbstractMaze(int a,int b,String view){
        this(a, b, null, view, true);
    }

    @Override
    public boolean isFinish(){
        return finish;
    }
    @Override
    public boolean isCompleted(){
        return mazecomplet;
    }
    @Override
    public String getView(){
        return this.view;
    }
    @Override
    public void setView(String view){
        this.view = view;
    }
    @Override
    public void setFinish(boolean finish){this.finish = finish;}
    @Override
    public void setMazecomplet(boolean mazecomplet){this.mazecomplet = mazecomplet;}

    @Override
    public Difficulty getDifficulty(){
        return this.difficulty;
    }

    @Override
    public void clearEnd(){
        if (this.grid != null) {
            for (int i = 0; i < this.grid.length; i++) {
                for (int j = 0; j < this.grid[0].length; j++) {
                    if (this.grid[i][j] == Cell.End) {
                        this.grid[i][j] = Cell.Empty;
                    }
                }
            }
        }
        this.end = null;
    }

    /**
     * Méthode abstraite pour la génération du contenu du labyrinthe (murs, chemins).
     * Doit être implémentée par les sous-classes.
     */
    public abstract void generate();

    /**
     * Place la sortie du labyrinthe en utilisant une exploration en arbre.
     * Cette méthode tente de trouver les "feuilles" les plus profondes de l'arbre d'exploration
     * à partir du point de départ pour y placer la sortie, assurant ainsi un chemin long.
     */
    protected void placeEndViaABR(){
        clearEnd();
        boolean[][] visited = new boolean[grid.length][grid[0].length];
        Map<Integer, List<int[]>> leavesByDepth = new HashMap<>();
        exploreABRIterative(start[0], start[1], visited, leavesByDepth, rand);
        if (!leavesByDepth.isEmpty()) {
            int maxDepth = Collections.max(leavesByDepth.keySet());
            List<int[]> deepestLeaves = leavesByDepth.get(maxDepth);
            int[] selectedLeaf = deepestLeaves.get(rand.nextInt(deepestLeaves.size()));
            this.grid[selectedLeaf[0]][selectedLeaf[1]] = Cell.End;
            this.end = new int[]{selectedLeaf[0], selectedLeaf[1]};
        }else{
            int er = grid.length - 2;
            int ec = grid[0].length - 2;
            this.grid[er][ec] = Cell.End;
            this.end = new int[]{er, ec};
        }
        if(this.grid.length >= 2 && this.grid[0].length>=2 && this.grid[1][2]==Cell.Wall && this.grid[2][1]==Cell.Wall){
            if(rand.nextDouble(1)<0.5) {
                this.grid[1][2] = Cell.End;
                this.end = new int[]{1, 2};
            }else{
                this.grid[2][1] = Cell.End;
                this.end = new int[]{2, 1};
            }
        }
    }

    /**
     * State for iterative exploration.
     */
    private record ExplorationState(int row, int col, int depth) {}

    /**
     * Iterative method to explore the maze like a tree to find deep leaves.
     * Used by {@link #placeEndViaABR()}. This version avoids StackOverflowError on large mazes.
     */
    private void exploreABRIterative(int startRow, int startCol, boolean[][] visited, Map<Integer, List<int[]>> leavesByDepth, Random rand) {
        Deque<ExplorationState> stack = new ArrayDeque<>();
        stack.push(new ExplorationState(startRow, startCol, 0));

        while (!stack.isEmpty()) {
            ExplorationState current = stack.pop();
            int row = current.row;
            int col = current.col;
            int depth = current.depth;

            if(visited[row][col]) {
                continue;
            }
            visited[row][col] = true;

            List<int[]> validMoves = new ArrayList<>();
            for (Direction dir : Direction.values()) {
                int newRow = row + dir.getDir()[1];
                int newCol = col + dir.getDir()[0];
                if (newRow >= 0 && newRow < grid.length &&
                    newCol >= 0 && newCol < grid[0].length &&
                    !visited[newRow][newCol] && grid[newRow][newCol] != Cell.Wall) {
                    validMoves.add(new int[]{newRow, newCol});
                }
            }

            if (validMoves.isEmpty()) {
                leavesByDepth.computeIfAbsent(depth, k -> new ArrayList<>()).add(new int[]{row, col});
            } else {
                Collections.shuffle(validMoves, rand);
                // Push children to the stack.
                for (int i = 0; i < Math.min(2, validMoves.size()); i++) {
                    int[] move = validMoves.get(i);
                    stack.push(new ExplorationState(move[0], move[1], depth + 1));
                }
            }
        }
    }


    /**
     * Crée un chemin garanti entre deux points en "creusant" un passage.
     * Ajoute également quelques ouvertures aléatoires sur les côtés pour créer des branches.
     * @param startPos Le point de départ du chemin.
     * @param endPos Le point d'arrivée du chemin.
     */
    protected void carveGuaranteedPath(int[] startPos, int[] endPos) {
        if (startPos == null || endPos == null) return;
        int r = startPos[0];
        int c = startPos[1];
        int tr = endPos[0];
        int tc = endPos[1];
        int h = grid.length;
        int w = grid[0].length;
        grid[r][c] = Cell.Start;
        grid[tr][tc] = Cell.End;
        while (r != tr || c != tc) {
            boolean moveRow = (r != tr) && (c == tc || rand.nextBoolean());
            if (moveRow) {
                r += Integer.compare(tr, r);
            } else {
                c += Integer.compare(tc, c);
            }
            if (r >= 0 && r < h && c >= 0 && c < w) {
                if (!(r == tr && c == tc)) grid[r][c] = Cell.Empty;
                if (r + 1 < h && rand.nextDouble() < 0.25) grid[r + 1][c] = Cell.Empty;
                if (r - 1 >= 0 && rand.nextDouble() < 0.25) grid[r - 1][c] = Cell.Empty;
                if (c + 1 < w && rand.nextDouble() < 0.25) grid[r][c + 1] = Cell.Empty;
                if (c - 1 >= 0 && rand.nextDouble() < 0.25) grid[r][c - 1] = Cell.Empty;
            }
        }
        grid[startPos[0]][startPos[1]] = Cell.Start;
        grid[endPos[0]][endPos[1]] = Cell.End;
    }

    /**
     * Vérifie s'il existe un chemin entre deux points en utilisant un parcours en largeur (BFS).
     * @param startPos Le point de départ.
     * @param endPos Le point d'arrivée.
     * @return true s'il existe un chemin, false sinon.
     */
    protected boolean isPath(int[] startPos, int[] endPos) {
        int h = grid.length;
        int w = grid[0].length;
        boolean[][] visited = new boolean[h][w];
        Queue<int[]> queue = new LinkedList<>();
        queue.add(startPos);
        visited[startPos[0]][startPos[1]] = true;
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            int x = p[0], y = p[1];
            if (x == endPos[0] && y == endPos[1])
                return true;
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : dirs) {
                int nx = x + d[0], ny = y + d[1];
                if (nx >= 0 && ny >= 0 && nx < h && ny < w &&
                        !visited[nx][ny] && grid[nx][ny] != Cell.Wall) {
                    visited[nx][ny] = true;
                    queue.add(new int[]{nx, ny});
                }
            }
        }
        return false;
    }

    /**
     * Sérialise l'état du labyrinthe en une chaîne de caractères pour la sauvegarde.
     * Format: "type:difficulté:largeur:hauteur:grille:estComplété:vue"
     * @return une chaîne représentant le labyrinthe.
     */
    @Override
    public String save(){
        StringBuilder finalSave = new StringBuilder();
        finalSave.append(this.getType()).append(":");
        int difficultyValue = (this.difficulty != null) ? (int)this.difficulty.getDif()/10 : 2;
        int largeur = this.grid.length;
        int longueur = this.grid[0].length;
        finalSave.append(difficultyValue).append(":").append(largeur).append(":").append(longueur).append(":");
        for(int i = 0; i<largeur; i++){
            for(int j = 0; j<longueur; j++){
                finalSave.append(grid[i][j].getID());
            }
        }
        finalSave.append(":");
        finalSave.append(this.isCompleted());
        finalSave.append(":");
        finalSave.append(this.view);
        return finalSave.toString();
    }

    /**
     * Vérifie si une cellule est un mur infranchissable.
     * Une porte verrouillée (LockedDoor) est considérée comme un mur.
     * @param x la coordonnée de ligne.
     * @param y la coordonnée de colonne.
     * @return true si la cellule est un mur, false sinon.
     */
    @Override
    public boolean isWall(int x, int y){
        Cell c = grid[x][y];
        if (c == null) return true;
        if (c == Cell.Wall) return true;
        if (c == Cell.LockedDoor) {
            Boolean locked = doorLocked.getOrDefault(posKey(x, y), false);
            return locked != null && locked;
        }
        return false;
    }

    /**
     * Marque une cellule comme "visitée" pour le brouillard de guerre.
     * @param x la coordonnée de ligne.
     * @param y la coordonnée de colonne.
     */
    @Override
    public void mark(int x, int y){
        if (marked == null) return;
        if (x >= 0 && x < marked.length && y >= 0 && y < marked[0].length) {
            marked[x][y] = true;
        }
    }

    /**
     * Vérifie si une cellule a été marquée comme "visitée".
     * @param x la coordonnée de ligne.
     * @param y la coordonnée de colonne.
     * @return true si la cellule est marquée, false sinon.
     */
    @Override
    public boolean isMarked(int x, int y){
        if (marked == null) return false;
        if (x >= 0 && x < marked.length && y >= 0 && y < marked[0].length) {
            return marked[x][y];
        }
        return false;
    };

    @Override
    public int getHeight() {
        return grid.length;
    }

    @Override
    public int getWidth() {
        return grid[0].length;
    }

    @Override
    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    @Override
    public int[] getStart() {if(this.start!=null){return this.start;}else{return null;}}

    @Override
    public int[] getEnd() {if(this.end!=null){return this.end;}else{return null;}}

    @Override
    public Cell[][] getGrid() {return grid;}

    /**
     * Retourne une chaîne identifiant le type de labyrinthe (ex: "perfect", "random").
     * @return le type du labyrinthe.
     */
    public abstract String getType();

    @Override
    public boolean isEnd(int[] position) {
        return this.getEnd()[0] == position[0] && this.getEnd()[1] == position[1];
    }
}