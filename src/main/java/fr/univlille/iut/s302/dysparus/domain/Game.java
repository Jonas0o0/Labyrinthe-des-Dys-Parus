package fr.univlille.iut.s302.dysparus.domain;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Game {
    private Maze mazeLibre;
    private ArrayList<Stage> stages;
    private Player player;

    public void move(Direction direction) { //
        int[] currentPlayerCell = new int[]{player.getx(), player.gety()}; // prend position courrante du joueur
        int[] directionWant = new int[]{ // calcule la position ou le joueur veut aller
                currentPlayerCell[0] + direction.getDir()[0],
                currentPlayerCell[1] - direction.getDir()[1]
        };
        Maze current = this.player.getCurrentMaze(); // recupere le maze courant du joueur
        if (!current.isWall(directionWant[0], directionWant[1])) {
            player.setX(directionWant[0]);
            player.setY(directionWant[1]);
        }
    }

    public void save() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Map<String, Object> root = new LinkedHashMap<>();
            Map<String, int> playerMap = new LinkedHashMap<>();
            playerMap.put("playerId", player.getId());
            Map<String, Integer> position = new LinkedHashMap<>();
            position.put("x", player.getX());
            position.put("y", player.getY());
            playerMap.put("position", position);

            // a faire stage continuer

            playerMap.put("stage", stageMap);
            playerMap.put("currentMaze", player.getCurrentMaze());
            root.put(player.getNickname(), playerMap);
        try (Writer writer = new FileWriter("src/main/resources/Data/Save.json")) {
            gson.toJson(root, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    load(){

    }
}
