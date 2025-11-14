package fr.univlille.iut.s302.dysparus.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import fr.univlille.iut.s302.dysparus.ui.javafx.View;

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
        View v = new View() {
            @Override
            public void update(Modele game) {
                updated.set(true);
            }

            @Override
            public void set(Modele game) {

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
}