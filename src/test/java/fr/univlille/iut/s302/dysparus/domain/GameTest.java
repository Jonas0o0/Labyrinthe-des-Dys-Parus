package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.ui.javafx.View;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;


import java.io.IOException;

public class GameTest {

    @Test
    public void shouldSetAndGetPlayer() {
        Game g = new Game();
        Player p = new Player("Alice");
        g.setPlayer(p);
        assertSame(p, g.getPlayer());
    }

    @Test
    public void shouldAddRemoveObserverAndNotify() {
        Game g = new Game();
        AtomicBoolean updated = new AtomicBoolean(false);
        View<Game> v = new View<Game>() {
            @Override
            public void update(Game game) {
                updated.set(true);
            }

            @Override
            public void set(Game game) {

            }
        };
        g.addAboObserver(v);
        g.notifyAbobserver();
        assertTrue(updated.get());
        updated.set(false);
        g.removeAboObserver(v);
        g.notifyAbobserver();
        assertFalse(updated.get());
    }

    @Test
    public void shouldStartModeProgressionAddsStage() {
        Game g = new Game();
        Player p = new Player("Bob");
        g.setPlayer(p);
        g.startModeProgression(1);
        assertNotNull(g.getStage());
        assertFalse(g.getStage().isEmpty());
    }

    @Test
    public void saveAndLoad_shouldPreserveGameState() throws IOException {
        Game originalGame = new Game();
        Player player = new Player("TestPlayer");
        originalGame.setPlayer(player);
        originalGame.startModeProgression(1);

        originalGame.save();

        Game loadedGame = Game.load("TestPlayer", "1");

        assertNotNull(loadedGame);
        assertEquals(originalGame.getPlayer().getNickname(), loadedGame.getPlayer().getNickname());
        assertEquals(originalGame.getPlayer().getScore(), loadedGame.getPlayer().getScore());
        assertEquals(originalGame.getStage().size(), loadedGame.getStage().size());
    }

    @Test
    public void startFreePlay_shouldCreateMaze() {
        Game g = new Game();
        g.startFreePlay(10, 10, 0.5, "Parfait", "OmniVue");
        assertNotNull(g.getMazeLibre());
        assertEquals(10, g.getMazeLibre().getWidth());
        assertEquals(10, g.getMazeLibre().getHeight());
    }

    @Test
    public void nextMaze_shouldCreateNewStageInProgressionMode() {
        Game g = new Game();
        Player p = new Player("TestPlayer");
        g.setPlayer(p);
        g.startModeProgression(1);
        g.getStage().getLast().getChallenge()[0].setMazecomplet(true);
        int initialStageCount = g.getStage().size();
        g.nextMaze();
        assertEquals(initialStageCount + 1, g.getStage().size());
    }

    @Test
    public void nextMaze_shouldCreateNewMazeInFreePlayMode() {
        Game g = new Game();
        g.startFreePlay(10, 10, 0.5, "Parfait", "OmniVue");
        Maze oldMaze = g.getMazeLibre();
        g.nextMaze();
        assertNotSame(oldMaze, g.getMazeLibre());
    }
}