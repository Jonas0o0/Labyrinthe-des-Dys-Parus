package fr.univlille.iut.s302.dysparus.domain.maze;

import fr.univlille.iut.s302.dysparus.domain.Cell;
import fr.univlille.iut.s302.dysparus.domain.Difficulty;

public class MazeFactory {

    public static Maze createMaze(String type, int width, int height, Difficulty difficulty, String view, double wallPercentage) {
        switch (type) {
            case "perfect":
                return new PerfectMaze(width, height, difficulty, view);
            case "random":
                return new RandomMaze(width, height, difficulty, view, wallPercentage);
            case "coop":
                return new CoopMaze(width, height, difficulty, view);
            default:
                throw new IllegalArgumentException("Unknown maze type: " + type);
        }
    }

    public static Maze createMazeWithSeed(String type, int width, int height, Difficulty difficulty, String view, double wallPercentage, long seed) {
        switch (type) {
            case "perfect":
                return new PerfectMaze(width, height, difficulty, view, seed);
            case "random":
                return new RandomMaze(width, height, difficulty, view, wallPercentage, seed);
            case "coop":
                // CoopMaze does not have a constructor with a seed yet.
                return new CoopMaze(width, height, difficulty, view);
            default:
                throw new IllegalArgumentException("Unknown maze type: " + type);
        }
    }

    public static Maze load(String mazeData){
        if (mazeData.startsWith("\"") && mazeData.endsWith("\"")) {
            mazeData = mazeData.substring(1, mazeData.length() - 1);
        }
        String[] coopParts = mazeData.split(";", -1);
        String mazeString = coopParts[0];
        String[] parts = mazeString.split(":");
        String type = parts[0];
        if(type.charAt(0) == '"'){
            type = type.substring(1);
        }
        int height = Integer.parseInt(parts[2]);
        int width = Integer.parseInt(parts[3]);
        String data = parts[4];
        boolean completed = Boolean.parseBoolean(parts[5]);
        String view = parts[6];
        long seed = System.currentTimeMillis();
        if (parts.length > 7) {
            seed = Long.parseLong(parts[7]);
        }
        int[] start = null;
        int[] end = null;

        Difficulty difficulty;
        switch (parts[1]) {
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

        AbstractMaze maze;
        switch (type) {
            case "PerfectMaze":
                maze = new PerfectMaze(width, height, difficulty, view, seed, false);
                break;
            case "RandomMaze":
                // The wall percentage is not saved, so we use a default value
                maze = new RandomMaze(width, height, difficulty, view, 0.5, seed, false);
                break;
            case "CoopMaze":
                maze = new CoopMaze(width, height, difficulty, view, seed, false);
                break;
            default:
                throw new IllegalArgumentException("Unknown maze type: " + type);
        }
        maze.grid = grid;
        maze.start = start;
        maze.end = end;
        maze.mazecomplet = completed;


        if (coopParts.length > 1) {
            if (maze instanceof CoopMaze) {
                CoopMaze coopMaze = (CoopMaze) maze;
                if (coopParts.length > 1 && !coopParts[1].isEmpty()) {
                    String[] leverDoorColorsData = coopParts[1].split("/");
                    for (String pair : leverDoorColorsData) {
                        String[] keyValue = pair.split("=");
                        if (keyValue.length == 2) {
                            coopMaze.leverDoorColors.put(keyValue[0], Integer.parseInt(keyValue[1]));
                        }
                    }
                }

                if (coopParts.length > 2 && !coopParts[2].isEmpty()) {
                    String[] leverToDoorData = coopParts[2].split("/");
                    for (String pair : leverToDoorData) {
                        String[] keyValue = pair.split("=");
                        if (keyValue.length == 2) {
                            String[] pos = keyValue[1].split(",");
                            if (pos.length == 2) {
                                coopMaze.leverToDoor.put(keyValue[0], new int[]{Integer.parseInt(pos[0]), Integer.parseInt(pos[1])});
                            }
                        }
                    }
                }

                if (coopParts.length > 3 && !coopParts[3].isEmpty()) {
                    String[] doorLockedData = coopParts[3].split("/");
                    for (String pair : doorLockedData) {
                        String[] keyValue = pair.split("=");
                        if (keyValue.length == 2) {
                            coopMaze.doorLocked.put(keyValue[0], Boolean.parseBoolean(keyValue[1]));
                        }
                    }
                }
            }
        }
        return maze;
    }
    
    public static Maze load(String maze,int difficultyLevel,int numStage) {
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
            return new PerfectMaze(size, size, difficulty,view);

        }
        return load(maze);
    }
}
