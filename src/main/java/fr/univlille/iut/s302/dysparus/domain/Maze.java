package fr.univlille.iut.s302.dysparus.domain;

import java.util.*;

import static java.lang.Math.max;

public class Maze {
    private boolean finish = false;
    private boolean mazecomplet =false;
    private boolean[][] marked;
    Cell[][] grid;
    Difficulty difficulty;
    private int[] start;
    private int[] end;
    private String view;
    private int[] start2ndPlayer;
    private Map<String, Integer> leverDoorColors;
    private String posKey(int row, int col) {
        return row + "," + col;
    }

    public Maze(Cell[][] grid, Difficulty difficulty, int [] start, int[] end, boolean complet,String view) {
        this.grid = grid;
        this.difficulty = difficulty;
        this.start = start;
        this.end = end;
        this.mazecomplet = complet;
        this.view=view;
        this.leverDoorColors = new HashMap<>();
        clearMarks();
    }

    private void clearMarks() { //permet d'initialiser ou réinitialiser les cases marquées
        if (grid != null && grid.length > 0 && grid[0].length > 0) {
            this.marked = new boolean[grid.length][grid[0].length];
        } else {
            this.marked = new boolean[0][0];
        }
    }

    public Maze(Cell[][] grid, Difficulty difficult, int[] start, int[] end,String view) {
        this(grid,difficult,start,end,false,view);
    }

    public Maze(int a, Difficulty difficulty,String view) {
        this (a, a, difficulty,view);
        generatePerfectMaze(a,a);
    }

    public Maze(int a, int b, Difficulty difficulty,String view) {
        this.grid = new Cell[a][b];
        this.difficulty = difficulty;
        this.view=view;
        this.marked = new boolean[a][b];
        this.leverDoorColors = new HashMap<>();
        clearMarks();
    }
    public Maze(int a,int b,String view){
        this.grid = new Cell[a][b];
        this.view=view;
        this.marked = new boolean[a][b];
        this.leverDoorColors = new HashMap<>();
        clearMarks();
    }

    public boolean isFinish(){
        return finish;
    }
    public boolean isCompleted(){
        return mazecomplet;
    }
    public String getView(){
        return this.view;
    }
    public void setView(String view){
        this.view = view;
    }
    public void setFinish(boolean finish){this.finish = finish;}
    public void setMazecomplet(boolean mazecomplet){this.mazecomplet = mazecomplet;}
    public void generatePerfectMaze(int a){
        generatePerfectMaze(a, a);
    }

    public Difficulty getDifficulty(){
        return this.difficulty ;
    }

    public void generateCoopMaze(int width, int height) {
        Random rand = new Random();
        if (width < 7) width = 7;
        if (height < 7) height = 7;
        grid = new Cell[height][width];
        this.marked = new boolean[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                grid[r][c] = Cell.Wall;
            }
        }
        int sr1 = 1, sc1 = 1;  // Start joueur 1
        int sr2 = 1, sc2 = width - 2;  // Start joueur 2
        boolean[][] visited1 = new boolean[height][width];
        boolean[][] visited2 = new boolean[height][width];
        carvePath(sr1, sc1, visited1, rand); // Créer le chemin du joueur 1
        carvePath(sr2, sc2, visited2, rand); // Créer le chemin du joueur 2
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (visited1[r][c] || visited2[r][c]) {
                    grid[r][c] = Cell.Empty;
                }
            }
        }
        this.grid[sr1][sc1] = Cell.Start;
        this.start = new int[]{sr1, sc1};
        this.grid[sr2][sc2] = Cell.Start2;
        this.start2ndPlayer = new int[]{sr2, sc2};
        int er = height / 2;
        int ec = width / 2;
        if (grid[er][ec] == Cell.Wall) {
            for (int dr = -2; dr <= 2; dr++) {
                for (int dc = -2; dc <= 2; dc++) {
                    int nr = er + dr;
                    int nc = ec + dc;
                    if (nr > 0 && nr < height - 1 && nc > 0 && nc < width - 1 && grid[nr][nc] == Cell.Empty) {
                        er = nr;
                        ec = nc;
                        break;
                    }
                }
            }
        }
        this.grid[er][ec] = Cell.End;
        this.end = new int[]{er, ec};
        placeLockAndLevers(rand, height, width);
        if (!isPath(start, end) || !isPath(start2ndPlayer, end)) {
            carveGuaranteedPath(start, end, rand);
            carveGuaranteedPath(start2ndPlayer, end, rand);
        }
    }

    private void carvePath(int startR, int startC, boolean[][] visited, Random rand) {
        Deque<int[]> stack = new ArrayDeque<>();
        visited[startR][startC] = true;
        stack.push(new int[]{startR, startC});
        int[][] dirs = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            int r = cur[0];
            int c = cur[1];
            List<int[]> neighbors = new ArrayList<>();
            for (int[] d : dirs) {
                int nr = r + d[0], nc = c + d[1];
                if (nr >= 1 && nr < this.grid.length - 1 && nc >= 1 && nc < this.grid[0].length - 1 && !visited[nr][nc]) {
                    neighbors.add(new int[]{nr, nc});
                }
            }
            if (!neighbors.isEmpty()) {
                int[] next = neighbors.get(rand.nextInt(neighbors.size()));
                int nr = next[0], nc = next[1];
                int wr = r + (nr - r) / 2;
                int wc = c + (nc - c) / 2;
                visited[wr][wc] = true;
                visited[nr][nc] = true;
                stack.push(new int[]{nr, nc});
            } else {
                stack.pop();
            }
        }
    }

    private void placeLockAndLevers(Random rand, int height, int width) {
        List<int[]> emptyPositions = new ArrayList<>();
        for (int r = 2; r < height - 2; r++) {
            for (int c = 2; c < width - 2; c++) {
                if (this.grid[r][c] == Cell.Empty) {
                    boolean isHorizontalCorridor = (this.grid[r][c-1] != Cell.Wall && this.grid[r][c+1] != Cell.Wall &&
                            this.grid[r-1][c] == Cell.Wall && grid[r+1][c] == Cell.Wall);
                    boolean isVerticalCorridor = (this.grid[r-1][c] != Cell.Wall && this.grid[r+1][c] != Cell.Wall &&
                            this.grid[r][c-1] == Cell.Wall && this.grid[r][c+1] == Cell.Wall);

                    if (isHorizontalCorridor || isVerticalCorridor) {
                        emptyPositions.add(new int[]{r, c});
                    }
                }
            }
        }
        int numDoors = Math.min(2 + rand.nextInt(3), emptyPositions.size());
        Collections.shuffle(emptyPositions, rand);

        for (int i = 0; i < numDoors && i < emptyPositions.size(); i++) {
            int[] pos = emptyPositions.get(i);
            grid[pos[0]][pos[1]] = Cell.LockedDoor;
            int colorIndex = i % 4;
            String doorKey = posKey(pos[0], pos[1]);
            leverDoorColors.put(doorKey, colorIndex);
            placeLeverForDoor(pos, colorIndex, rand, height, width);
        }
    }

    private void placeLeverForDoor(int[] doorPos, int colorIndex, Random rand, int height, int width) {
        List<int[]> leverPositions = new ArrayList<>();
        for (int r = 1; r < height - 1; r++) {
            for (int c = 1; c < width - 1; c++) {
                if (grid[r][c] == Cell.Empty) {
                    int distance = Math.abs(r - doorPos[0]) + Math.abs(c - doorPos[1]);
                    if (distance > 5) {
                        leverPositions.add(new int[]{r, c});
                    }
                }
            }
        }
        if (!leverPositions.isEmpty()) {
            int[] leverPos = leverPositions.get(rand.nextInt(leverPositions.size()));
            grid[leverPos[0]][leverPos[1]] = Cell.Lever;
            String leverKey = posKey(leverPos[0], leverPos[1]);
            leverDoorColors.put(leverKey, colorIndex);
        }
    }

    public void placeEndViaABR(){
        Random rand = new Random();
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
            Random alea = new Random();
            if(alea.nextDouble(1)<0.5) {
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

    public void generateRandomMaze(int width, int height, double wallPercentage) {
        if (width < 3) width = 3;
        if (height < 3) height = 3;
        Random rand = new Random();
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
            carveGuaranteedPath(start, end, rand);
        }
    }

    public void generatePerfectMaze(int width, int height) {
        do {
            Random rand = new Random();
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
        } while (!isPath(start, end));
    }

    private void carveGuaranteedPath(int[] startPos, int[] endPos, Random rand) {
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

    public String save(){
        StringBuilder finalSave = new StringBuilder();
        int difficultyValue = (this.difficulty != null) ? (int)this.difficulty.getDif()/25 : 2;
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

    boolean isWall(int x, int y){return grid[x][y]!=null && grid[x][y].equals(Cell.Wall);}
    public void mark(int x, int y){
        if (marked == null) return;
        if (x >= 0 && x < marked.length && y >= 0 && y < marked[0].length) {
            marked[x][y] = true;
        }
    }
    public boolean isMarked(int x, int y){
        if (marked == null) return false;
        if (x >= 0 && x < marked.length && y >= 0 && y < marked[0].length) {
            return marked[x][y];
        }
        return false;
    };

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
        if (this.finish != other.finish) {
            return false;
        }
        if (this.difficulty != other.difficulty) {
            return false;
        }
        if (!Arrays.equals(this.start, other.start)) {
            return false;
        }
        if (!Arrays.equals(this.end, other.end)) {
            return false;
        }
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
            default -> difficulty = Difficulty.Normal; // Valeur par défaut sinon crash !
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

        String view =parts[5];

        return new Maze(grid, difficulty,start,end,view);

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
            String view= "OmniVue";
            return new Maze(size, size, difficulty,view);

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
            default -> difficulty = Difficulty.Normal; // Valeur par défaut sinon crash !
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
        String view= parts[5];
        return new Maze(grid, difficulty,start,end,complet,view);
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

    public int[] getStart2ndPlayer() {if(this.start2ndPlayer!=null){return this.start2ndPlayer;}else{return null;}}

    public int[] getEnd() {if(this.end!=null){return this.end;}else{return null;}}

    public Integer getCellColor(int row, int col) {
        String key = posKey(row, col);
        return leverDoorColors.getOrDefault(key, null);
    }

    public boolean getFinish(){return this.finish;}
    public boolean getMazecomplet(){return this.mazecomplet;}
    public Cell[][] getGrid() {return grid;}

    public boolean isEnd(int[] position) {
        return this.getEnd()[0] == position[0] && this.getEnd()[1] == position[1];
    }
}
