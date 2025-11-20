package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;
import fr.univlille.iut.s302.dysparus.domain.Direction;

import java.util.*;

import static java.lang.Math.max;

public abstract class AbstractMaze implements Maze {
    protected boolean finish = false;
    protected boolean mazecomplet =false;
    protected boolean[][] marked;
    protected Cell[][] grid;
    protected Difficulty difficulty;
    protected int[] start;
    protected int[] end;
    protected String view;
    protected long seed;
    protected Random rand;
    protected int[] start2ndPlayer;
    protected Map<String, Integer> leverDoorColors;
    protected Map<String,int[]> leverToDoor;
    protected Map<String,Boolean> doorLocked;
    protected String posKey(int row, int col) {
        return row + "," + col;
    }

    public AbstractMaze(Cell[][] grid, Difficulty difficulty, int [] start, int[] end, boolean complet,String view, long seed) {
        this.grid = grid;
        this.difficulty = difficulty;
        this.start = start;
        this.end = end;
        this.mazecomplet = complet;
        this.view=view;
        this.leverDoorColors = new HashMap<>();
        this.leverToDoor=new HashMap<>();
        this.doorLocked=new HashMap<>();
        this.seed = seed;
        this.rand = new Random(seed);
        clearMarks();
    }

    public AbstractMaze(Cell[][] grid, Difficulty difficulty, int [] start, int[] end, boolean complet,String view) {
        this(grid, difficulty, start, end, complet, view, System.currentTimeMillis());
    }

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

    public AbstractMaze(int a, int b, Difficulty difficulty,String view, long seed, boolean generate) {
        this.grid = new Cell[a][b];
        this.difficulty = difficulty;
        this.view=view;
        this.marked = new boolean[a][b];
        this.leverDoorColors = new HashMap<>();
        this.leverToDoor=new HashMap<>();
        this.doorLocked=new HashMap<>();
        this.seed = seed;
        this.rand = new Random(seed);
        clearMarks();
        if (generate) {
            generate();
        }
    }

    public AbstractMaze(int a, int b, Difficulty difficulty,String view, long seed) {
        this(a, b, difficulty, view, seed, true);
    }

    public AbstractMaze(int a, int b, Difficulty difficulty,String view) {
        this(a, b, difficulty, view, System.currentTimeMillis());
    }
    public AbstractMaze(int a,int b,String view){
        this(a, b, null, view, System.currentTimeMillis());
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

    public abstract void generate();

    protected void placeEndViaABR(){
        clearEnd();
        boolean[][] visited = new boolean[grid.length][grid[0].length];
        Map<Integer, List<int[]>> leavesByDepth = new HashMap<>();
        exploreABR(start[0], start[1], 0, visited, leavesByDepth, rand);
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

    private void exploreABR(int row, int col, int depth, boolean[][] visited, Map<Integer, List<int[]>> leavesByDepth, Random rand) {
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
            return;
        }
        Collections.shuffle(validMoves, rand);
        for (int i = 0; i < Math.min(2, validMoves.size()); i++) {
            int[] move = validMoves.get(i);
            exploreABR(move[0], move[1], depth + 1, visited, leavesByDepth, rand);
        }
    }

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
        finalSave.append(":");
        finalSave.append(this.seed);
        return finalSave.toString();
    }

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

    @Override
    public void mark(int x, int y){
        if (marked == null) return;
        if (x >= 0 && x < marked.length && y >= 0 && y < marked[0].length) {
            marked[x][y] = true;
        }
    }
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

    public abstract String getType();

    @Override
    public boolean isEnd(int[] position) {
        return this.getEnd()[0] == position[0] && this.getEnd()[1] == position[1];
    }
}
