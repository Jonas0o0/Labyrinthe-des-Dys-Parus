package fr.univlille.iut.s302.dysparus.domain;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import fr.univlille.iut.s302.dysparus.ui.javafx.View;

import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Game {
    private String gameID;
    private Maze mazeLibre;
    private ArrayList<Stage> stage;
    private Player player;
    private final List<View> observers ;

    public Game(String gameID, Maze mazeLibre, ArrayList<Stage> stage) {
        this.gameID = gameID;
        this.mazeLibre = mazeLibre;
        this.stage = stage;
        this.player = null;
        this.observers = new ArrayList<>();
    }
    public Game(){
        this.gameID = null;
        this.mazeLibre = null;
        this.stage = null;
        this.player = null;
        this.observers = new ArrayList<>();
    }

    public void setPlayer(Player player){
        this.player=player;
    }
    public Player getPlayer(){
        return this.player;
    }

    public void addAboObserver(View view){
        this.observers.add(view);
    }
    public void notifyAbobserver(){
        for (View view : this.observers) {
            view.update(this);
        }
    }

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

    public void save()throws  IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File saveFile = new File("src/main/resources/Data/Save.json");

        //save la game actif
        Map<String, Object> saveEntry = new LinkedHashMap<>();
        saveEntry.put("gameID", this.gameID);
        Map<String, Integer> position = new LinkedHashMap<>();
        position.put("x", player.getX());
        position.put("y", player.getY());
        saveEntry.put("position", position);
        Map<String, ArrayList<String>> stageMap = new LinkedHashMap<>();
        for (Stage st : stage) {
            stageMap.put(String.valueOf(st.getNumStage()), st.save());
        }
        saveEntry.put("stage", stageMap);
        saveEntry.put("currentMaze", player.getCurrentMaze().save());
        Map<String, List<Map<String, Object>>> allSave = new LinkedHashMap<>();
        try (Reader reader = new FileReader(saveFile)) {
            Type type = new TypeToken<Map<String, List<Map<String, Object>>>>() {}.getType(); //TypeToken c'est pour garder les type meme si on save dans le json avec gson
            Map<String, List<Map<String, Object>>> read = gson.fromJson(reader, type);
            if (read != null) allSave = read;
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        String name = player.getNickname();
        List<Map<String, Object>> nameSave = allSave.getOrDefault(name, new ArrayList<>()); // on prend ses saves ou on créer un nouveau endroit ou save si il a pas
        boolean replaced = false;
        for (int i = 0; i < nameSave.size(); i++) {
            Object tmp = nameSave.get(i).get("gameID");
            if (tmp.toString().equals(this.gameID)) {
                nameSave.set(i, saveEntry);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            nameSave.add(saveEntry);
        }
        allSave.put(name, nameSave);
        try (Writer writer = new FileWriter(saveFile)) {
            gson.toJson(allSave, writer);
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }
    public static Game load(String nickname, String gameID) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File saveFile = new File("src/main/resources/Data/Save.json");
        try (Reader reader = new FileReader(saveFile)) {
            Type type = new TypeToken<Map<String, List<Map<String, Object>>>>() {
            }.getType();
            Map<String, List<Map<String, Object>>> allSaves = gson.fromJson(reader, type);
            List<Map<String, Object>> savesForName = allSaves.get(nickname);
            return null;

        }catch (IOException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    public int load(String nickname){
        Gson gson = new GsonBuilder().create();
        File saveFile = new File("src/main/resources/Data/Save.json");
        Map<String, List<Map<String, Object>>> allSave = new LinkedHashMap<>();
        try (Reader reader = new FileReader(saveFile)) {
            Type type = new TypeToken<Map<String, List<Map<String, Object>>>>() {}.getType(); //TypeToken c'est pour garder les type meme si on save dans le json avec gson
            allSave = gson.fromJson(reader, type);
            if (allSave == null){
                return 0;
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
        List<Map<String, Object>> nameSave =   allSave.getOrDefault(nickname, new ArrayList<>());
        int result=0;
        result= nameSave.size();
        return result;
    }
}
