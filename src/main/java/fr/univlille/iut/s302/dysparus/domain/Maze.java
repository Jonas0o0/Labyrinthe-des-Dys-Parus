package fr.univlille.iut.s302.dysparus.domain;

import java.util.*;

public class Maze {
    private boolean finish = false;
    private boolean mazecomplet =false;
    Cell[][] grid;
    Difficulty difficulty;
    private int[] start;
    private int[] end;

    public Maze(Cell[][] grid, Difficulty difficulty, int [] start, int[] end, boolean complet) {
        this.grid = grid;
        this.difficulty = difficulty;
        this.start = start;
        this.end = end;
        this.finish = complet;
    }
    public Maze(Cell[][] grid, Difficulty difficult, int[] start, int[] end) {
        this(grid,difficult,start,end,false);
    }

    public Maze(int a, Difficulty difficulty){
        this (a, a, difficulty);
        generateMaze(a,a);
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
    public boolean isCompleted(){
        return mazecomplet;
    }
    public void setFinish(boolean finish){this.finish = finish;}
    public void setMazecomplet(boolean mazecomplet){this.mazecomplet = mazecomplet;}
    public void generateMaze(int a){
        generateMaze(a, a, difficulty.getDif());
    }

    public void generateMaze(int a, int b){
        generateMaze(a, b, difficulty.getDif());
    }
    public Difficulty getDifficulty(){
        return this.difficulty ;
    }
    public void generateMaze(int width, int height, double wallPercentage) {
        do {
            Random rand = new Random();
            if (width < 3) width = 3 - 1;
            if (height < 3) height = 3;
            grid = new Cell[height][width];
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
                int r = cur[0], c = cur[1];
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
            grid[height - 3][width - 3] = Cell.End;
            end = new int[]{height - 3, width - 3};
        } while (!isPath(start, end));
    }

        private boolean isPath(int[] startPos, int[] endPos) {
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

    void verifyMaze() {
        if (grid == null || grid.length == 0 || grid[0].length == 0) {
            finish = false;
            return;
        }
        int h = grid.length;
        int w = grid[0].length;
        int[] startPos = null;
        int[] endPos = null;
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                if (grid[i][j] == Cell.Start)
                    startPos = new int[]{i, j};
                else if (grid[i][j] == Cell.End)
                    endPos = new int[]{i, j};
            }
        }
        if (startPos == null || endPos == null) {
            finish = false;
            return;
        }
        finish = isPath(startPos, endPos);
    }

    String save(){
        StringBuilder finalSave = new StringBuilder();
        int difficultyValue = (int)this.difficulty.getDif()/25;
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
        return finalSave.toString();
    }

    boolean isWall(int x, int y){return grid[x][y]!=null && grid[x][y].equals(Cell.Wall);}
    void mark(int x, int y){grid[x][y].setMarked(true);};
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Maze other = (Maze) obj;

        // Comparaison de finish
        if (this.finish != other.finish) {
            return false;
        }

        // Comparaison de difficulty
        if (this.difficulty != other.difficulty) {
            return false;
        }

        // Comparaison des tableaux start et end
        if (!Arrays.equals(this.start, other.start)) {
            return false;
        }
        if (!Arrays.equals(this.end, other.end)) {
            return false;
        }

        // Comparaison de la grille (tableau 2D)
        if (this.grid == null && other.grid == null) {
            return true;
        }
        if (this.grid == null || other.grid == null) {
            return false;
        }
        if (this.grid.length != other.grid.length) {
            return false;
        }

        for (int i = 0; i < this.grid.length; i++) {
            if (!Arrays.equals(this.grid[i], other.grid[i])) {
                return false;
            }
        }

        return true;
    }
    public static Maze load(String maze){
        String[] parts = maze.split(":");
        int height = Integer.parseInt(parts[1]);
        int width = Integer.parseInt(parts[2]);
        String data = parts[3];
        int[] start = null;
        int[] end = null;

        Difficulty difficulty;
        switch (parts[0]) {
            case "1" -> difficulty = Difficulty.Easy;
            case "2" -> difficulty = Difficulty.Normal;
            case "3" -> difficulty = Difficulty.Hard;
            default -> difficulty = null;
        }

        Cell[][] grid = new Cell[height][width];
        int index = 0;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int cellId = Character.getNumericValue(data.charAt(index++));
                grid[i][j] = Cell.fromId(cellId);
                if (grid[i][j] == Cell.Start) {
                    start = new int[]{i, j};
                } else if (grid[i][j] == Cell.End) {
                    end = new int[]{i, j};
                }
            }
        }
        return new Maze(grid, difficulty,start,end);

    }



    public static Maze load(String maze,int difficultyLevel,int numStage) {
        System.out.println("Maze reçu = " + maze);
        if(maze.equals("0")){
            int size = numStage * 2 + 10;
            Difficulty difficulty;
            switch (difficultyLevel) {
                case 1 -> difficulty = Difficulty.Easy;
                case 2 -> difficulty = Difficulty.Normal;
                case 3 -> difficulty = Difficulty.Hard;
                default -> difficulty = Difficulty.Normal;
            }
            return new Maze(size, size, difficulty);

            }

        String[] parts = maze.split(":");
        int height = Integer.parseInt(parts[1]);
        int width = Integer.parseInt(parts[2]);
        String data = parts[3];
        int[] start = null;
        int[] end = null;

        Difficulty difficulty;
        switch (parts[0]) {
            case "1" -> difficulty = Difficulty.Easy;
            case "2" -> difficulty = Difficulty.Normal;
            case "3" -> difficulty = Difficulty.Hard;
            default -> difficulty = null;
        }

        Cell[][] grid = new Cell[height][width];
        int index = 0;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int cellId = Character.getNumericValue(data.charAt(index++));
                grid[i][j] = Cell.fromId(cellId);
                if (grid[i][j] == Cell.Start) {
                    start = new int[]{i, j};
                } else if (grid[i][j] == Cell.End) {
                    end = new int[]{i, j};
                }
            }
            }
            boolean complet= Boolean.parseBoolean(parts[4]);
            return new Maze(grid, difficulty,start,end,complet);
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
    public boolean getFinish(){return this.finish;}
    public boolean getMazecomplet(){return this.mazecomplet;}
    public Cell[][] getGrid() {return grid;}

    public boolean isEnd(int[] position) {
        return this.getEnd()[0] == position[0] && this.getEnd()[1] == position[1];
    }
}
