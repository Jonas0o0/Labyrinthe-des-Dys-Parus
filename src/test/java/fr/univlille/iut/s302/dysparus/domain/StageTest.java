package fr.univlille.iut.s302.dysparus.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StageTest {
    @Test
    void canGoNext_shouldReturnTrueIfAtLeastOneMazeFinished() {
        Maze easy = new Maze(3, Difficulty.Easy);
        Maze normal = new Maze(3, Difficulty.Normal);
        Maze hard = new Maze(3, Difficulty.Hard);

        // Simule un seul labyrinthe terminé
        normal.setFinish(true);

        Stage stage = new Stage(new Maze[]{easy, normal, hard}, 1);

        assertTrue(stage.canGoNext(),
                "canGoNext() doit retourner true si au moins un des trois labyrinthes est terminé");
    }

    @Test
    void canGoNext_shouldReturnFalseIfNoMazeFinished() {
        Maze easy = new Maze(3, Difficulty.Easy);
        Maze normal = new Maze(3, Difficulty.Normal);
        Maze hard = new Maze(3, Difficulty.Hard);

        Stage stage = new Stage(new Maze[]{easy, normal, hard}, 2);

        assertFalse(stage.canGoNext(),
                "canGoNext() doit retourner false si aucun des labyrinthes n’est terminé");
    }

    @Test
    void save_shouldReturnThreeSerializedMazes() {
        Maze easy = new Maze(3, Difficulty.Easy);
        Maze normal = new Maze(3, Difficulty.Normal);
        Maze hard = new Maze(3, Difficulty.Hard);

        Stage stage = new Stage(new Maze[]{easy, normal, hard}, 3);
        ArrayList<String> saveList = stage.save();

        assertEquals(3, saveList.size(),
                "La sauvegarde d’un stage doit contenir trois chaînes, une par labyrinthe");
        assertTrue(saveList.getFirst().matches("\\d+:\\d+:\\d+:.*"),
                "Chaque sauvegarde doit respecter le format attendu");
    }

    @Test
    void load_shouldRecreateStagesFromSavedData() {
        Maze easy = new Maze(3, Difficulty.Easy);
        Maze normal = new Maze(3, Difficulty.Normal);
        Maze hard = new Maze(3, Difficulty.Hard);

        Stage original = new Stage(new Maze[]{easy, normal, hard}, 5);
        Map<String, List<String>> fakeData = new HashMap<>();
        fakeData.put(String.valueOf(original.getNumStage()), original.save());

        ArrayList<Stage> loadedStages = Stage.load(fakeData);

        assertEquals(1, loadedStages.size(),
                "load() doit recréer exactement un stage à partir des données");
        Stage loaded = loadedStages.getFirst();
        assertEquals(original.getNumStage(), loaded.getNumStage(),
                "Le numéro du stage chargé doit correspondre à celui du stage sauvegardé");
        assertEquals(3, loaded.getChallenge().length,
                "Le stage chargé doit contenir trois labyrinthes");
    }

    @Test
    void constructor_shouldCreateThreeMazesWithCorrectDifficulties() {
        Stage stage = new Stage();
        Maze[] challenges = stage.getChallenge();

        assertEquals(3, challenges.length, "Un stage doit contenir exactement trois labyrinthes");
        assertEquals(Difficulty.Easy, challenges[0].difficulty, "Le premier doit être de difficulté Easy");
        assertEquals(Difficulty.Normal, challenges[1].difficulty, "Le deuxième doit être de difficulté Normal");
        assertEquals(Difficulty.Hard, challenges[2].difficulty, "Le troisième doit être de difficulté Hard");
    }

}