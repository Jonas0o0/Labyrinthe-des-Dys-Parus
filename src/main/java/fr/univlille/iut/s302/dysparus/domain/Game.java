package fr.univlille.iut.s302.dysparus.domain;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.ui.javafx.GamePane;
import fr.univlille.iut.s302.dysparus.ui.javafx.View;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

public class Game extends AbstractModele<Game> {
    private String gameID;
    private Maze mazeLibre;
    private ArrayList<Stage> stage;
    private Player player;
    private final List<View> observers ;
    private String vue;
    private double wallDensity;

    public Game(String gameID, Maze mazeLibre, ArrayList<Stage> stage) {
        this.gameID = gameID;
        this.mazeLibre = mazeLibre;
        this.stage = stage;
        this.player = null;
        this.observers = new ArrayList<>();
    }
    public Game(String gameID,ArrayList<Stage> stage, Player player){
        this.gameID = gameID;
        this.mazeLibre = null;
        this.stage = stage;
        this.player = player;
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
    public String getvue(){return this.vue;}
    public double getWallDensity(){return this.wallDensity;}

    public int getScore(){
        return this.player.getScore();
    }

    public void startFreePlay(int width, int height, Double wall, String type) {

        this.player = new Player("");
        this.wallDensity = wall;
        if (this.player == null) {
            throw new IllegalStateException("Game.player non initialisé : appelez game.setPlayer(...) avant startFreePlay()");
        }

        if(type.equals("Parfait")) {
            this.vue=type;
            this.mazeLibre = new Maze(width, height, App.vue);
            this.mazeLibre.generatePerfectMaze(width, height);
            this.setCurrent(this.mazeLibre);        // <-- ajouté
            this.player.setCurrentMaze(this.mazeLibre);
            int[] start = this.mazeLibre.getStart();
            if (start == null) {
                throw new IllegalStateException("Start du labyrinthe non défini !");
            }
            this.player.setX(start[1]); // colonne = x
            this.player.setY(start[0]); // ligne = y
        } else if(type.equals("Aléatoire")){
            this.vue=type;
            this.mazeLibre = new Maze(width, height,App.vue);
            this.mazeLibre.generateRandomMaze(width, height, wall);
            this.setCurrent(this.mazeLibre);        // <-- ajouté
            this.player.setCurrentMaze(this.mazeLibre);
            int[] start = this.mazeLibre.getStart();
            if (start == null) {
                throw new IllegalStateException("Start du labyrinthe non défini !");
            }
            this.player.setX(start[1]); // colonne = x
            this.player.setY(start[0]); // ligne = y
        }
    }

    public Maze getMazeLibre(){return this.mazeLibre;}

    public void setCurrent(Maze newCurrent){
        this.player.setCurrentMaze(newCurrent);
        if (!newCurrent.isCompleted()){
            this.player.setX(newCurrent.getStart()[0]);
            this.player.setY(newCurrent.getStart()[1]);
        }else {
            this.player.setX(newCurrent.getEnd()[0]);
            this.player.setY(newCurrent.getEnd()[1]);
        }

        this.notifyAbobserver();
    }
    public Maze getCurrentMaze(){
        return this.player.getCurrentMaze();
    }

    public boolean isCompleted(){
        return this.getCurrentMaze().isCompleted();
    }
    public void complete(){
        this.getCurrentMaze().setFinish(true);
    }
    public void move(Direction direction) {
        int[] currentPlayerCell = new int[]{player.getX(), player.getY()};
        int[] orientation = new int[]{
                currentPlayerCell[0] + direction.getDir()[0],
                currentPlayerCell[1] + direction.getDir()[1]
        };

        Maze current = this.player.getCurrentMaze();
        int[] end = current.getEnd();
        if (orientation[0] >= 0 && orientation[0] < current.getHeight()
                && orientation[1] >= 0 && orientation[1] < current.getWidth()) {
            if (!current.getMazecomplet()) {
                if (!current.isWall(orientation[0], orientation[1])) {
                    player.setX(orientation[0]);
                    player.setY(orientation[1]);
                    player.setScore(player.getScore() + 1);
                    if (player.getX() == end[0] && player.getY() == end[1]) {
                        if (this.stage != null) {
                            current.setMazecomplet(true);
                            if (current.difficulty != null) {
                                player.setScore(player.getScore() + (int) current.difficulty.getDif() - 20);
                            }
                            if (this.stage != null && !this.stage.isEmpty() && this.stage.getLast().canGoNext()) {
                                stage.add(new Stage());
                            }
                        }else{
                                startFreePlay(current.getWidth(), current.getHeight(),this.wallDensity,this.vue );
                        }
                    }
                }
            }
            this.notifyAbobserver();
        }
    }

    public ArrayList<Stage> getStage(){
        return this.stage;
    }

    public void save()throws  IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        File saveFile = new File("src/main/resources/Data/Save.json");

        Map<String, Object> saveEntry = new LinkedHashMap<>();
        saveEntry.put("gameID", this.gameID);
        Map<String, Integer> position = new LinkedHashMap<>();
        saveEntry.put("counter", Stage.count);
        position.put("x", player.getX());
        position.put("y", player.getY());
        saveEntry.put("position", position);
        saveEntry.put("score", player.getScore());
        Map<String, ArrayList<String>> stageMap = new LinkedHashMap<>();
        if (stage != null) {
            for (Stage st : stage) {
                stageMap.put(String.valueOf(st.getNumStage()), st.save());
            }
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
        List<Map<String, Object>> currentSaveall= new LinkedList<>();
        try (Reader reader = new FileReader(saveFile)) {
            Type type = new TypeToken<Map<String, List<Map<String, Object>>>>() {
            }.getType();
            Map<String, List<Map<String, Object>>> allSaves = gson.fromJson(reader, type);
            List<Map<String, Object>> savesForName = allSaves.get(nickname);
            if(savesForName!=null) {
                currentSaveall=savesForName;
            }else{
                System.out.printf("Erreur Ligne 202");
                return null;
            }
        }catch (IOException e) {
            System.err.println(e.getMessage());
        }
        Map<String, Object> loadingSave=null;
        int idx =0;
        while(loadingSave==null && idx <currentSaveall.size() ){
            Map<String, Object> tmp = currentSaveall.get(idx);
            if (tmp.get("gameID").toString().equals(gameID)){
                loadingSave=tmp;
            }
            idx++;
        }
        if (loadingSave == null){ System.out.println("erreur ligne 217");return null;}
        Number n = (Number) loadingSave.get("counter");
        Stage.count= n.intValue();
        String idString=(String )loadingSave.get("gameID");
        int id= Integer.parseInt(idString);
        JsonObject pos = gson.toJsonTree(loadingSave.get("position")).getAsJsonObject();
        int pox = pos.get("x").getAsInt();
        int poy = pos.get("y").getAsInt();
        Player p=new Player(nickname);
        p.setX(pox);
        p.setY(poy);
        int score = ((Number) loadingSave.get("score")).intValue();
        p.setScore(score);
        JsonElement currentMazeEl = gson.toJsonTree(loadingSave.get("currentMaze"));
        Maze maze = Maze.load(gson.toJson(currentMazeEl));
        p.setCurrentMaze(maze);
        Type stageType = new TypeToken<Map<String, List<String>>>(){}.getType();
        Map<String, List<String>> stageMap = gson.fromJson(gson.toJsonTree(loadingSave.get("stage")), stageType);
        ArrayList<Stage> stages = Stage.load(stageMap);

        return new Game(gameID, stages,p);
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
    public void resetCount(){
        Stage.count=0;
    }

    public void clear(){
        this.resetCount();
        this.stage=null;
        this.gameID="1";
        this.mazeLibre=null;
    }

    public void startModeProgression(int nbgame){
        if(nbgame == 0) {
            this.clear();
        }
        this.gameID=""+nbgame;
        if(this.stage==null){
            this.stage = new ArrayList<>();
        }
        Stage newStage1 = new Stage();
        Stage newStage2 = new Stage();
        Stage newStage3 = new Stage("LocalVue", false);
        Stage newStage4 = new Stage(false);
        Stage newStage5 = new Stage("FogVue");
        Stage newStage6 = new Stage("ExploreVue");
        stage.add(newStage1);
        stage.add(newStage2);
        stage.add(newStage3);
        stage.add(newStage4);
        stage.add(newStage5);
        stage.add(newStage6);
        player.setCurrentMaze(newStage1.getChallenge()[0]);
    }

    @Override
    protected Game getThis() {
        return this;
    }

    public void startModeCoop(int width, int height, String player1Name, String player2Name) {
        if (width < 15) width = 15;
        if (height < 15) height = 15;
        this.gameID = "coop_" + System.currentTimeMillis();
        this.mazeLibre = new Maze(width, height, App.vue);
        this.mazeLibre.generateCoopMaze(width, height);
        this.player = new Player(player1Name);
        this.player.setCurrentMaze(this.mazeLibre);
        int[] start1 = this.mazeLibre.getStart();
        if (start1 == null) {
            throw new IllegalStateException("Point de départ du joueur 1 non défini !");
        }
        this.player.setX(start1[1]); // colonne = x
        this.player.setY(start1[0]); // ligne = y
        this.setCurrent(this.mazeLibre);
        System.out.println("Mode coopératif initialisé :");
        System.out.println("  - Joueur 1 (" + player1Name + ") : position [" + start1[0] + ", " + start1[1] + "]");
        int[] start2 = this.mazeLibre.getStart2ndPlayer();
        if (start2 != null) {
            System.out.println("  - Joueur 2 (" + player2Name + ") : position [" + start2[0] + ", " + start2[1] + "]");
        }
        int[] end = this.mazeLibre.getEnd();
        if (end != null) {
            System.out.println("  - Objectif : position [" + end[0] + ", " + end[1] + "]");
        }
    }

    // Surcharge avec valeurs par défaut pour tester
    public void startModeCoop() {
        startModeCoop(20, 20, "Joueur1", "Joueur2");
    }
}
