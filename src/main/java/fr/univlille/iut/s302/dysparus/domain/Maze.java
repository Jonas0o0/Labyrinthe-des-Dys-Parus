package fr.univlille.iut.s302.dysparus.domain;

import java.util.*;

public class Maze {
    private boolean finish = false;
    Cell[][] grid;
    Difficulty difficulty;
    private int[] start;
    private int[] end;

    public Maze(Cell[][] grid, Difficulty difficulty) {
        this.grid = grid;
        this.difficulty = difficulty;
    }

    public Maze(int a, Difficulty difficulty){
        this (a, a, difficulty);
    }

    public Maze(int a, int b) {
        this.grid = new Cell[a][b];
    }

    public Maze(int a, int b, Difficulty difficulty) {
        this.grid = new Cell[a][b];
        this.difficulty = difficulty;
    }

    public boolean isFinish(){
        return finish;
    }
    public void setFinish(boolean finish){this.finish = finish;}
    public void generateMaze(int a){
        generateMaze(a, a, difficulty.getDif());
    }

    public void generateMaze(int a, int b){
        generateMaze(a, b, difficulty.getDif());
    }

    public void generateMaze(int width, int height, double wallPercentage) {
        Random alea = new Random();
        int attempts = 0;
        int maxAttempts = 5;
        do {
            attempts++;
            grid = new Cell[height][width];
            for (int i = 0; i < height; i++)
                for (int j = 0; j < width; j++)
                    grid[i][j] = Cell.Wall;
            int x = 0;
            int y = 0;
            grid[0][0] = Cell.Start;
            this.start = new int[]{0, 0};
            int tx = height - 1;
            int ty = width - 1;
            while (x != tx || y != ty) {
                if (x == tx) {
                    y++;
                } else if (y == ty) {
                    x++;
                } else {
                    if (alea.nextBoolean()) x++;
                    else y++;
                }
                grid[x][y] = Cell.Empty;
            }
            grid[tx][ty] = Cell.End;
            this.start = new int[]{tx, ty};
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    if (grid[i][j] == Cell.Start || grid[i][j] == Cell.End) continue;
                    if (grid[i][j] == Cell.Empty) continue;
                    if (alea.nextDouble() < wallPercentage) grid[i][j] = Cell.Wall;
                    else grid[i][j] = Cell.Empty;
                }
            }
            verifyMaze();
        } while (!isFinish() && attempts < maxAttempts);
    }

    private boolean isPath() {
        int h = grid.length, w = grid[0].length;
        boolean[][] visited = new boolean[h][w];
        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{0, 0});
        visited[0][0] = true;

        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            int x = p[0], y = p[1];
            if (grid[x][y] == Cell.End)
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

    void verifyMaze(){
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            finish = false;
            return;
        }
        int h = grid.length, w = grid[0].length;
        if (grid[0][0] != Cell.Start || grid[h - 1][w - 1] != Cell.End) {
            finish = false;
            return;
        }
        finish = isPath();
    }

    String save(){
        StringBuilder finalSave = new StringBuilder();
        int difficultyValue = (int)this.difficulty.getDif()/25;
        int largeur = this.grid.length;
        int longueur = this.grid[0].length;
        finalSave.append(difficultyValue).append(":").append(largeur).append(":").append(longueur).append(":");
        for(int i = 0; i<largeur; i++){
            for(int j = 0; j<longueur; j++){
                finalSave.append(grid[i][j]);
            }
        }
        return finalSave.toString();
    }

    boolean isWall(int x, int y){return grid[x][y]!=null && grid[x][y].equals(Cell.Wall);}
    boolean isPath(int x, int y){return grid[x][y]!=null && grid[x][y].equals(Cell.Empty);}
    void mark(int x, int y){
        grid[x][y].setMarked(true);};
    boolean isMarked(int x, int y){return grid[x][y].getMarked();};

    public String toString(){
        StringBuilder sb = new StringBuilder();
        for (Cell[] cells : grid) {
            for (Cell cell : cells) {
                sb.append(cell.toString().charAt(0)).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public static Maze load(String maze){
        String[] parts = maze.split(":");
        Cell[][] grid =new Cell[Integer.parseInt(parts[1])][Integer.parseInt(parts[2])];
        Difficulty difficulty;
        if(parts[0].equals("1")){
            difficulty = Difficulty.Easy;
        } else if(parts[0].equals("2")){
            difficulty = Difficulty.Normal;
        } else if(parts[0].equals("3")){
            difficulty = Difficulty.Hard;
        }
        else{
            difficulty = null;
        }
        for(int i = 0; i< Integer.parseInt(parts[1]);i++){
            for(int t=0;i<Integer.parseInt(parts[2]);t++){
                char currentcell= parts[3].charAt(0);
                parts[3].substring(1);
                grid[i][t]=Cell.fromId(Integer.parseInt(String.valueOf(currentcell)));
            }
        }

        Maze result = new Maze(grid,difficulty);
        return result;
    }

    public int getHeight() {
        return grid.length;
    }

    public int getWidth() {
        return grid[0].length;
    }

    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    public int[] getStart() {if(this.start!=null){return this.start;}else{return null;}}

    public int[] getEnd() {if(this.end!=null){return this.end;}else{return null;}}

    public Cell[][] getGrid() {return grid;}
}
