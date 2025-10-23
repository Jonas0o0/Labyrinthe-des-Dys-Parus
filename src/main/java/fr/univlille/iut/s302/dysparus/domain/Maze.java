package fr.univlille.iut.s302.dysparus.domain;

import java.util.*;

public class Maze {
    private boolean finish;
    Cell[][] maze;
    Difficulty difficulty;

    boolean isFinish(){
        return finish;
    }

    void generateMaze(int a){
        generateMaze(a, a, difficulty.getDif());
    }

    public void generateMaze(int width, int height, double wallPercentage) {
        maze = new Cell[height][width];
        Random rand = new Random();
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                maze[i][j] = Cell.Empty;
            }
        }
        maze[0][0] = Cell.Start;
        maze[height - 1][width - 1] = Cell.End;
        generatePath(0, 0, height - 1, width - 1);
        int totalCells = width * height;
        int wallsToAdd = (int) (totalCells * wallPercentage);

        for (int i = 0; i < wallsToAdd; i++) {
            int r = rand.nextInt(height);
            int c = rand.nextInt(width);
            if (maze[r][c] == Cell.Empty) {
                Cell[][] backup = copyMaze();
                maze[r][c] = Cell.Wall;

                if (!isPath()) {
                    maze = backup;
                }
            }
        }
        finish = false;
    }

    // DFS
    private void generatePath(int sx, int sy, int ex, int ey) {
        Stack<int[]> stack = new Stack<>();
        boolean[][] visited = new boolean[maze.length][maze[0].length];
        stack.push(new int[]{sx, sy});

        while (!stack.isEmpty()) {
            int[] pos = stack.pop();
            int x = pos[0], y = pos[1];
            visited[x][y] = true;
            if (x == ex && y == ey) break;
            List<int[]> directions = Arrays.asList(
                    new int[]{1, 0}, new int[]{-1, 0},
                    new int[]{0, 1}, new int[]{0, -1}
            );
            Collections.shuffle(directions);

            for (int[] d : directions) {
                int nx = x + d[0], ny = y + d[1];
                if (nx >= 0 && ny >= 0 && nx < maze.length && ny < maze[0].length && !visited[nx][ny]) {
                    maze[nx][ny] = Cell.Empty;
                    stack.push(new int[]{nx, ny});
                }
            }
        }
    }

    private Cell[][] copyMaze() {
        int h = maze.length, w = maze[0].length;
        Cell[][] copy = new Cell[h][w];
        for (int i = 0; i < h; i++)
            copy[i] = maze[i].clone();
        return copy;
    }

    // BFS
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
