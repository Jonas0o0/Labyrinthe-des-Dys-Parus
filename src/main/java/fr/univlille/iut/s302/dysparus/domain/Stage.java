package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.MazeFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Stage {
    protected static int count=0;
    private final Maze[] challenge;
    private final int numStage;

    public Stage() {
        this(App.vue, true);
    }

    public Stage(boolean alea) {
        this(App.vue, alea);
    }

    public Stage(String vue) {
        this(vue, true);
    }

    public Stage(String vue, boolean alea){
        count++;
        this.numStage = count;
        int size = numStage*2+10;
        Maze easy = alea ? MazeFactory.createMaze("random", size, size, Difficulty.Easy, vue, Difficulty.Easy.getDif()/100) : MazeFactory.createMaze("perfect", size, size, Difficulty.Easy, vue, 0);
        Maze normal = alea ? MazeFactory.createMaze("random", size, size, Difficulty.Normal, vue, Difficulty.Normal.getDif()/100) : MazeFactory.createMaze("perfect", size, size, Difficulty.Normal, vue, 0);
        Maze hard = alea ? MazeFactory.createMaze("random", size, size, Difficulty.Hard, vue, Difficulty.Hard.getDif()/100) : MazeFactory.createMaze("perfect", size, size, Difficulty.Hard, vue, 0);
        this.challenge = new Maze[]{easy, normal, hard};
    }

    public Stage(Maze[] challenge,  int numStage){
        this.challenge = challenge;
        this.numStage = numStage;
    }

    public Maze[] getChallenge() {
        return challenge;
    }

    public int getNumStage() {return numStage;}

    public boolean canGoNext() {
        if (challenge == null) return false;
        for (Maze maze : challenge) {
            if (maze != null && maze.isCompleted()) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<String> save() {
        ArrayList<String> stageSave = new ArrayList<>();
        for (Maze maze : challenge) {
            if (maze.isCompleted()) {
                stageSave.add(maze.save());
            }else{
                stageSave.add("0:"+maze.getView());
            }

        }
        return stageSave;
    }

    public static ArrayList<Stage> load(Map<String, List<String>> stageSave) {
        ArrayList<Stage> stageList = new ArrayList<>();

        stageSave.forEach((key, value) -> {
            int numStage = Integer.parseInt(key);
            Maze[] mazes = new Maze[3];
            for (int i = 0; i < 3; i++) {
                String data = value.get(i);
                Difficulty diff = Difficulty.values()[i];

                if (data.split(":")[0].equals("0")) {
                    int size = numStage * 2 + 10;
                    mazes[i] = MazeFactory.createMaze("perfect", size, size, diff, data.split(":")[1], 0);
                } else {
                    mazes[i] = MazeFactory.load(data, numStage, i);
                }
            }

            stageList.add(new Stage(mazes, numStage));
        });

        return stageList;
    }
}
