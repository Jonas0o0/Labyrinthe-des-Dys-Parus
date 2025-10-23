package fr.univlille.iut.s302.dysparus.domain;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Game {
    private Maze mazeLibre;
    private ArrayList<Stage> stage;
    private Player player;

    public void move(Direction direction) { //

        int[] currentPlayerCell = new int[]{player.getX(), player.getY()};

        int[] orientation = new int[]{
                currentPlayerCell[0] + direction.getDir()[0],
                currentPlayerCell[1] - direction.getDir()[1]
        };

        Maze current = this.player.getCurrentMaze(); // recupere le maze courant du joueur

        if (!current.isWall(orientation[0], orientation[1])) {
            player.setX(orientation[0]);
            player.setY(orientation[1]);
        }
    }

    public void save() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File saveFile = new File("src/main/resources/Data/Save.json");

        Map<String, Object> playerMap = new LinkedHashMap<>();
        playerMap.put("playerId", player.getId());
        Map<String, Integer> position = new LinkedHashMap<>();
        position.put("x", player.getX());
        position.put("y", player.getY());
        playerMap.put("position", position);

        Map<String,ArrayList<String>> stageMap=new LinkedHashMap<>();
        for (Stage stage : stage) {
            stageMap.put(""+stage.getNumStage(),stage.save());
        }
        playerMap.put("stage", stageMap);
        playerMap.put("currentMaze", player.getCurrentMaze());
        Map<String, Object> allsave = new LinkedHashMap<>();
        if (saveFile.exists()) { // sauvegarde tous le fichier éviter de perdre donnée
            try (Reader reader = new FileReader(saveFile)) {
                Type type = new TypeToken<Map<String, Object>>(){}.getType();//TypeToken c'est pour garder les type meme si on save dans le json avec gson
                allsave = gson.fromJson(reader, type);
            } catch (IOException e) {
                System.out.println(e);
            }
        }
        allsave.put(player.getNickname(), playerMap);
        try (Writer writer = new FileWriter(saveFile)) {
            gson.toJson(allsave, writer);
        } catch (IOException e) {
            System.out.println(e);
        }
    }

    void load(String nickname){

    }
}
