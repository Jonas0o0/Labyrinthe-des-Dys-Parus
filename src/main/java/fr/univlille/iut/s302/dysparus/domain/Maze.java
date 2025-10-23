package fr.univlille.iut.s302.dysparus.domain;

import java.util.*;

public class Maze {
    private boolean finish;
    Cell[][] maze;
    Difficulty difficulty;

    public Maze(boolean finish, Cell[][] maze, Difficulty difficulty) {
        this.finish = finish;
        this.maze = maze;
        this.difficulty = difficulty;
    }

    boolean isFinish(){
        return finish;
    }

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
            maze = new Cell[height][width];
            for (int i = 0; i < height; i++)
                for (int j = 0; j < width; j++)
                    maze[i][j] = Cell.Wall;
            int x = 0;
            int y = 0;
            maze[0][0] = Cell.Start;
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
                maze[x][y] = Cell.Empty;
            }
            maze[tx][ty] = Cell.End;
            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    if (maze[i][j] == Cell.Start || maze[i][j] == Cell.End) continue;
                    if (maze[i][j] == Cell.Empty) continue;
                    if (alea.nextDouble() < wallPercentage) maze[i][j] = Cell.Wall;
                    else maze[i][j] = Cell.Empty;
                }
            }
            verifyMaze();
        } while (!isFinish() && attempts < maxAttempts);
    }

    private boolean isPath() {
        int h = maze.length, w = maze[0].length;
        boolean[][] visited = new boolean[h][w];
        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{0, 0});
        visited[0][0] = true;

        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            int x = p[0], y = p[1];
            if (maze[x][y] == Cell.End)
                return true;
            int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] d : dirs) {
                int nx = x + d[0], ny = y + d[1];
                if (nx >= 0 && ny >= 0 && nx < h && ny < w &&
                        !visited[nx][ny] && maze[nx][ny] != Cell.Wall) {
                    visited[nx][ny] = true;
                    queue.add(new int[]{nx, ny});
                }
            }
        }
        return false;
    }

    void verifyMaze(){
        if (maze == null || maze.length == 0 || maze[0].length == 0) {
            finish = false;
            return;
        }
        int h = maze.length, w = maze[0].length;
        if (maze[0][0] != Cell.Start || maze[h - 1][w - 1] != Cell.End) {
            finish = false;
            return;
        }
        finish = isPath();
    }

    void save(){}

    boolean isWall(int x, int y){return maze[x][y].equals(Cell.Wall);}
    boolean isPath(int x, int y){return maze[x][y].equals(Cell.Empty);}
    void mark(int x, int y){maze[x][y].setMarked(true);};
    boolean isMarked(int x, int y){return maze[x][y].getMarked();};

    public String toString(){
        StringBuilder sb = new StringBuilder();
        for (Cell[] cells : maze) {
            for (Cell cell : cells) {
                sb.append(cell.toString().charAt(0)).append(" ");
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
