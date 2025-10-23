package fr.univlille.iut.s302.dysparus.domain;

import java.lang.reflect.Array;
import java.rmi.MarshalException;
import java.util.ArrayList;
import java.util.HashMap;

public class Stage {
    private static int count;
    private final Maze[] challenge;
    private final int numStage;

    public Stage(){
        count++;
        this.numStage = count;
        int size = numStage*2+2;
        Maze easy = new Maze(size, Difficulty.Easy);
        Maze normal = new Maze(size, Difficulty.Normal);
        Maze hard = new Maze(size, Difficulty.Hard);
        this.challenge = new Maze[]{easy,normal,hard};
    }

    public Maze[] getChallenge() {
        return challenge;
    }

    public int getNumStage() {return numStage;}

    public boolean canGoNext(){
        for (Maze maze : challenge) {
            if (maze.isFinish()) {
                return maze.isFinish();
            }
        }
        return false;
    }

    public ArrayList<String> save(){
        ArrayList<String> stageSave = new ArrayList<String>();
        for (Maze maze : challenge) {
            stageSave.add(maze.save());
        }
        return stageSave;
    }
}
