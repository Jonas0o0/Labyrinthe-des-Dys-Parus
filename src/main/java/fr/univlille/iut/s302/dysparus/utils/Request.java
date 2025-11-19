package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.domain.maze.CoopMaze;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.MazeFactory;
import fr.univlille.iut.s302.dysparus.domain.Player;

public class Request {
    public static String toString(boolean load){
        return "0:"+ (load ? "1" : "0");
    }
    public static String toString(Player p, int player) {
        return "2:"+player+":"+p.getX() + ":" + p.getY();
    }
    public static String toString(Maze m){
        if (m instanceof CoopMaze) {
            return "1:"+((CoopMaze) m).saveCoop();
        }
        return "1:"+m.save();
    }

    public static Maze toRealMaze(String s){
        return MazeFactory.load(s.substring(2,s.length()));
    }
    public static int[] toRealPos(String s){
        int[] res=new int[3];
        String[] parts=s.split(":");
        res[0]=Integer.parseInt(parts[2]);
        res[1]=Integer.parseInt(parts[3]);
        res[2]=Integer.parseInt(parts[1]);
        return res;
    }

    public static boolean toRealBool(String s){
        String[] parts=s.split(":");
        return parts[1].equals("1");
    }
}
