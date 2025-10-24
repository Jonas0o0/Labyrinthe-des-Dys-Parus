package fr.univlille.iut.s302.dysparus.domain;

import java.lang.reflect.Array;
import java.rmi.MarshalException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Stage {
    protected static int count=0;
    private final Maze[] challenge;
    private final int numStage;

    public Stage(){
        count++;
        this.numStage = count;
        int size = numStage*2+10;
        Maze easy = new Maze(size, Difficulty.Easy);
        Maze normal = new Maze(size, Difficulty.Normal);
        Maze hard = new Maze(size, Difficulty.Hard);
        this.challenge = new Maze[]{easy,normal,hard};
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
            if (maze != null && maze.isFinish()) {
                return true;
            }
        }
        return false;
    }


    public ArrayList<String> save(){
        ArrayList<String> stageSave = new ArrayList<String>();
        for (Maze maze : challenge) {
            if(maze.isFinish()){
                stageSave.add(maze.save());
            }else{
                stageSave.add("0");
            }

        }
        return stageSave;
    }

    public static ArrayList<Stage> load(Map<String, List<String>> stageSave){
        ArrayList<Stage> stageList = new ArrayList<Stage>();

        stageSave.forEach((key, value) -> {
            Maze[] mazes = new Maze[3];
            for(int i = 0;i<3;i++){
                mazes[i] = Maze.load(value.get(i));
            }
            stageList.add(new Stage(mazes,Integer.parseInt(key)));
        });
        return stageList;
    }
}
