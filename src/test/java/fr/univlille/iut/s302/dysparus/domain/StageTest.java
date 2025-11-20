package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.MazeFactory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StageTest {
    private final String vue="OmniVue";
    @Test
    void canGoNext_shouldReturnTrueIfAtLeastOneMazeFinished() {
        Maze easy = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Easy, vue, 0);
        Maze normal = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Normal, vue, 0);
        Maze hard = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Hard, vue, 0);

        // Simule un seul labyrinthe terminé
        normal.setMazecomplet(true);

        Stage stage = new Stage(new Maze[]{easy, normal, hard}, 1);

        assertTrue(stage.canGoNext(),
                "canGoNext() doit retourner true si au moins un des trois labyrinthes est terminé");
    }

    @Test
    void canGoNext_shouldReturnFalseIfNoMazeFinished() {
        Maze easy = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Easy, vue, 0);
        Maze normal = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Normal, vue, 0);
        Maze hard = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Hard, vue, 0);

        Stage stage = new Stage(new Maze[]{easy, normal, hard}, 2);

        assertFalse(stage.canGoNext(),
                "canGoNext() doit retourner false si aucun des labyrinthes n’est terminé");
    }
    @Test
    void save_shouldReturnSavedStringsForFinishedMazesAndZeroForOthers() {
        Maze easy = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Easy, vue, 0);
        Maze normal = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Normal, vue, 0);
        Maze hard = MazeFactory.createMaze("perfect", 5, 5, Difficulty.Hard, vue, 0);

        // Marquer easy et hard comme terminés, normal non terminé
        easy.setMazecomplet(true);
        // normal reste non terminé
        hard.setMazecomplet(true);

        Stage stage = new Stage(new Maze[]{easy, normal, hard}, 1);

        ArrayList<String> saved = stage.save();

        assertEquals(3, saved.size(), "La sauvegarde doit contenir trois entrées");
        assertEquals(easy.save(), saved.get(0), "La première entrée doit être la sauvegarde du labyrinthe easy");
        assertEquals("0:OmniVue", saved.get(1), "La deuxième entrée doit être \"0\" pour un labyrinthe non terminé");
        assertEquals(hard.save(), saved.get(2), "La troisième entrée doit être la sauvegarde du labyrinthe hard");
    }

    @Test
    public void testLoadStageFromMap() {
        // --- 1️⃣ Création d'une Map de sauvegarde simulée ---
        Map<String, List<String>> stageSave = new HashMap<>();

        // Chaque stage a une clé (le numéro de stage)
        // et une liste de 3 chaînes représentant les Maze sauvegardés
        List<String> mazeSaves = new ArrayList<>();
        // Chaque string doit suivre le format : type:difficulty:height:width:gridData:completed:view
        mazeSaves.add("PerfectMaze:1:2:2:0000:true:FogVue");
        mazeSaves.add("PerfectMaze:2:2:2:0000:false:FogVue");
        mazeSaves.add("PerfectMaze:3:2:2:0000:true:OmniVue");

        stageSave.put("1", mazeSaves);

        // --- 2️⃣ Appel de la méthode à tester ---
        ArrayList<Stage> stages = Stage.load(stageSave);

        // --- 3️⃣ Vérifications ---
        assertNotNull(stages, "La liste des stages ne doit pas être nulle");
        assertEquals(1, stages.size(), "Il doit y avoir un seul stage chargé");

        Stage stage = stages.get(0);
        assertNotNull(stage, "Le stage chargé ne doit pas être nul");

        // Vérifie que le stage contient bien 3 Maze
        Maze[] mazes = stage.getChallenge(); // ⚠️ méthode supposée exister
        assertNotNull(mazes, "Les mazes du stage ne doivent pas être nuls");
        assertEquals(3, mazes.length, "Le stage doit contenir 3 Maze");

        // Vérifie que chaque Maze a bien les bonnes dimensions
        for (Maze m : mazes) {
            assertNotNull(m, "Chaque Maze doit être correctement chargé");
            assertEquals(2, m.getHeight());
            assertEquals(2, m.getWidth());
        }

        // Vérifie que le numéro du stage est bien celui de la clé "1"
        assertEquals(1, stage.getNumStage());
    }

    @Test
    void constructor_shouldCreateThreeMazesWithCorrectDifficulties() {
        Stage stage = new Stage();
        Maze[] challenges = stage.getChallenge();

        assertEquals(3, challenges.length, "Un stage doit contenir exactement trois labyrinthes");
        assertEquals(Difficulty.Easy, challenges[0].getDifficulty(), "Le premier doit être de difficulté Easy");
        assertEquals(Difficulty.Normal, challenges[1].getDifficulty(), "Le deuxième doit être de difficulté Normal");
        assertEquals(Difficulty.Hard, challenges[2].getDifficulty(), "Le troisième doit être de difficulté Hard");
    }

}