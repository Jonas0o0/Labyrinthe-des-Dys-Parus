package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.App;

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
        Maze easy = new Maze(size, Difficulty.Easy, vue);
        Maze normal = new Maze(size, Difficulty.Normal, vue);
        Maze hard = new Maze(size, Difficulty.Hard, vue);
        if (alea){
            easy.generateRandomMaze(size, size, Difficulty.Easy.getDif());
            normal.generateRandomMaze(size, size, Difficulty.Normal.getDif());
            hard.generateRandomMaze(size, size, Difficulty.Hard.getDif());
        }else {
            easy.generatePerfectMaze(size, size, Difficulty.Easy.getDif());
            normal.generatePerfectMaze(size, size, Difficulty.Normal.getDif());
            hard.generatePerfectMaze(size, size, Difficulty.Hard.getDif());
        }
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
                    mazes[i] = new Maze(size, diff, data.split(":")[1]);
                    mazes[i].generatePerfectMaze(size, size, diff.getDif()); // attention , soucis logique
                } else {
                    mazes[i] = Maze.load(data, numStage, i);
                }
            }

            stageList.add(new Stage(mazes, numStage));
        });

        return stageList;
    }
}
