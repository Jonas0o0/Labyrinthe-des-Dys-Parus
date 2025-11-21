package fr.univlille.iut.s302.dysparus.domain;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.MazeFactory;
import fr.univlille.iut.s302.dysparus.ui.javafx.GamePane;
import fr.univlille.iut.s302.dysparus.ui.javafx.View;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

/**
 * Représente le contrôleur principal du jeu.
 * Cette classe gère la logique du jeu, y compris les joueurs, les labyrinthes,
 * la progression à travers les niveaux (stages), et la persistance de l'état du jeu.
 * Elle suit le patron de conception Observateur pour notifier les vues des changements.
 */
public class Game extends AbstractModele<Game> {
    private String gameID;
    private Maze mazeLibre;
    private ArrayList<Stage> stage;
    private Player player;
    private final List<View> observers ;
    private String vue;
    private String type;
    private double wallDensity;
    private Maze currentMaze;

    public Game(String gameID, Maze mazeLibre, ArrayList<Stage> stage) {
        this.gameID = gameID;
        this.mazeLibre = mazeLibre;
        this.stage = stage;
        this.player = null;
        this.observers = new ArrayList<>();
    }
    public Game(String gameID,ArrayList<Stage> stage, Player player, Maze current){
        this.gameID = gameID;
        this.mazeLibre = null;
        this.stage = stage;
        this.player = player;
        this.observers = new ArrayList<>();
        this.currentMaze = current;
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

    /**
     * Passe au labyrinthe suivant.
     * En mode progression, ajoute un nouveau niveau si possible.
     * En mode libre, génère un nouveau labyrinthe avec les mêmes paramètres.
     */
    public void nextMaze() {
        if (this.stage != null) {
            if (!this.stage.isEmpty() && this.stage.getLast().canGoNext()) {
                stage.add(new Stage());
            }
        } else {
            startFreePlay(this.currentMaze.getWidth(), this.currentMaze.getHeight(), this.wallDensity, this.type, this.vue);
        }
    }

    /**
     * Démarre une partie en mode libre.
     * @param width la largeur du labyrinthe.
     * @param height la hauteur du labyrinthe.
     * @param wall la densité des murs (pour labyrinthe aléatoire).
     * @param type le type de labyrinthe ("Parfait" ou "Aléatoire").
     * @param vue le type de vue.
     */
    public void startFreePlay(int width, int height, Double wall, String type, String vue) {

        this.player = new Player("");
        this.vue = vue;
        this.wallDensity = wall;
        if (this.player == null) {
            throw new IllegalStateException("Game.player non initialisé : appelez game.setPlayer(...) avant startFreePlay()");
        }

        if(type.equals("Parfait")) {
            this.type=type;
            this.mazeLibre = MazeFactory.createMaze("perfect", width, height, Difficulty.Normal, vue, 0);
            this.setCurrent(this.mazeLibre);
            this.currentMaze = this.mazeLibre;
            int[] start = this.mazeLibre.getStart();
            if (start == null) {
                throw new IllegalStateException("Start du labyrinthe non défini !");
            }
            this.player.setX(start[1]); // colonne = x
            this.player.setY(start[0]); // ligne = y
        } else if(type.equals("Aléatoire")){
            this.type=type;
            this.mazeLibre = MazeFactory.createMaze("random", width, height, Difficulty.Normal, vue, wall);
            this.setCurrent(this.mazeLibre);
            this.currentMaze = this.mazeLibre;
            int[] start = this.mazeLibre.getStart();
            if (start == null) {
                throw new IllegalStateException("Start du labyrinthe non défini !");
            }
            this.player.setX(start[1]); // colonne = x
            this.player.setY(start[0]); // ligne = y
        }
    }

    public Maze getMazeLibre(){return this.mazeLibre;}

    /**
     * Définit le labyrinthe actuel et positionne le joueur au départ.
     * @param newCurrent le nouveau labyrinthe actuel.
     */
    public void setCurrent(Maze newCurrent){
        this.currentMaze = newCurrent;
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
        return this.currentMaze;
    }

    /**
     * Vérifie si le labyrinthe actuel est terminé.
     * @return true si le labyrinthe est terminé, false sinon.
     */
    public boolean isCompleted(){
        return this.getCurrentMaze().isCompleted();
    }

    /**
     * Marque le labyrinthe actuel comme terminé.
     */
    public void complete(){
        this.getCurrentMaze().setFinish(true);
    }

    /**
     * Déplace le joueur dans une direction donnée.
     * Gère les collisions avec les murs, la mise à jour du score,
     * et la transition vers le labyrinthe suivant à l'arrivée.
     * @param direction la direction du déplacement.
     */
    public void move(Direction direction) {
        int[] currentPlayerCell = new int[]{player.getX(), player.getY()};
        int[] orientation = new int[]{
                currentPlayerCell[0] + direction.getDir()[0],
                currentPlayerCell[1] + direction.getDir()[1]
        };

        Maze current = this.currentMaze;
        int[] end = current.getEnd();
        if (orientation[0] >= 0 && orientation[0] < current.getHeight()
                && orientation[1] >= 0 && orientation[1] < current.getWidth()) {
            if (!current.isCompleted()) {
                if (!current.isWall(orientation[0], orientation[1])) {
                    player.setX(orientation[0]);
                    player.setY(orientation[1]);
                    if(this.stage != null) {
                        player.setScore(player.getScore() + 1);
                    }
                    if (player.getX() == end[0] && player.getY() == end[1]) {
                        if (this.stage != null) {
                            current.setMazecomplet(true);
                            if (current.getDifficulty() != null) {
                                player.setScore(player.getScore() + (int) current.getDifficulty().getDif() - 20);
                            }
                            if (this.stage != null && !this.stage.isEmpty() && this.stage.getLast().canGoNext()) {
                                stage.add(new Stage());
                            }
                        }else{
                            int tmpScore= player.getScore();
                            startFreePlay(current.getWidth(), current.getHeight(),this.wallDensity, this.type, this.vue);
                            this.player.setScore(tmpScore+1);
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

    /**
     * Sauvegarde l'état actuel de la partie dans un fichier JSON.
     * La sauvegarde est associée au pseudo du joueur.
     * @throws IOException si une erreur d'écriture se produit.
     */
    public void save()throws  IOException {
        if(this.currentMaze == null || this.mazeLibre != null) {
            return;
        }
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
        saveEntry.put("currentMaze", this.currentMaze.save());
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

    /**
     * Charge une partie depuis une sauvegarde.
     * @param nickname le pseudo du joueur.
     * @param gameID l'identifiant de la partie à charger.
     * @return une instance de {@link Game} représentant la partie chargée, ou null si non trouvée.
     */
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
        Maze maze = MazeFactory.load(gson.toJson(currentMazeEl));
        Type stageType = new TypeToken<Map<String, List<String>>>(){}.getType();
        Map<String, List<String>> stageMap = gson.fromJson(gson.toJsonTree(loadingSave.get("stage")), stageType);
        ArrayList<Stage> stages = Stage.load(stageMap);

        return new Game(gameID, stages,p, maze);
    }

    /**
     * Charge le nombre de sauvegardes pour un joueur donné.
     * @param nickname le pseudo du joueur.
     * @return le nombre de parties sauvegardées.
     */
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

    /**
     * Réinitialise l'état de la partie pour une nouvelle session.
     */
    public void clear(){
        this.resetCount();
        this.stage=null;
        this.gameID="1";
        this.mazeLibre=null;
    }

    /**
     * Démarre le mode progression en initialisant une série de niveaux prédéfinis.
     * @param nbgame le numéro de la partie en mode progression.
     */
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
        this.currentMaze = newStage1.getChallenge()[0];
    }

    @Override
    protected Game getThis() {
        return this;
    }
}
