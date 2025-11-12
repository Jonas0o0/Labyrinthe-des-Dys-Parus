package fr.univlille.iut.s302.dysparus.utils;

import fr.univlille.iut.s302.dysparus.domain.Maze;
import fr.univlille.iut.s302.dysparus.domain.Player;

public class Request {
    public static String toString(Player p, int player) {
        return "2:"+player+":"+p.getX() + ":" + p.getY();
    }
    public static String toString(Maze m){
        return "1:"+m.save();
    }
}
