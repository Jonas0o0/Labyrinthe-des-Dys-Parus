package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.App;
import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.MazeFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Représente un niveau (stage) dans le mode progression du jeu.
 * Chaque niveau est composé d'un ensemble de trois labyrinthes (défis)
 * correspondant à différentes difficultés (Facile, Normal, Difficile).
 */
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

    /**
     * Construit un nouveau niveau avec un ensemble de trois défis.
     * La taille des labyrinthes augmente avec le numéro du niveau.
     * @param vue le type de vue à utiliser pour les labyrinthes.
     * @param alea si true, génère des labyrinthes aléatoires ; sinon, des labyrinthes parfaits.
     */
    public Stage(String vue, boolean alea){
        count++;
        this.numStage = count;
        int size = numStage*2+10;
        Maze easy = alea ? MazeFactory.createMaze("random", size, size, Difficulty.Easy, vue, Difficulty.Easy.getDif()/100) : MazeFactory.createMaze("perfect", size, size, Difficulty.Easy, vue, 0);
        Maze normal = alea ? MazeFactory.createMaze("random", size, size, Difficulty.Normal, vue, Difficulty.Normal.getDif()/100) : MazeFactory.createMaze("perfect", size, size, Difficulty.Normal, vue, 0);
        Maze hard = alea ? MazeFactory.createMaze("random", size, size, Difficulty.Hard, vue, Difficulty.Hard.getDif()/100) : MazeFactory.createMaze("perfect", size, size, Difficulty.Hard, vue, 0);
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

    /**
     * Vérifie si le joueur peut passer au niveau suivant.
     * C'est possible si au moins un des défis du niveau actuel est terminé.
     * @return true si le joueur peut avancer, false sinon.
     */
    public boolean canGoNext() {
        if (challenge == null) return false;
        for (Maze maze : challenge) {
            if (maze != null && maze.isCompleted()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sérialise l'état des défis de ce niveau pour la sauvegarde.
     * Pour chaque défi, sauvegarde ses données s'il est terminé, ou une valeur par défaut sinon.
     * @return une liste de chaînes de caractères représentant l'état des défis.
     */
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

    /**
     * Charge une liste de niveaux à partir de données de sauvegarde.
     * @param stageSave une map où la clé est le numéro du niveau et la valeur est la liste des états des défis.
     * @return une liste d'objets {@link Stage} reconstitués.
     */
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
                    mazes[i] = MazeFactory.createMaze("perfect", size, size, diff, data.split(":")[1], 0);
                } else {
                    mazes[i] = MazeFactory.load(data, numStage, i);
                }
            }

            stageList.add(new Stage(mazes, numStage));
        });

        return stageList;
    }
}
