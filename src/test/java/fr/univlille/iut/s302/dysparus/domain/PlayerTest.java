package fr.univlille.iut.s302.dysparus.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {

    @Test
    public void shouldCreatePlayerWithDefaults() {
        Player p = new Player("Alice");
        assertEquals("Alice", p.getNickname());
        assertEquals(1, p.getX());
        assertEquals(1, p.getY());
        assertEquals(0, p.getScore());
        assertNull(p.getCurrentMaze());
    }

    @Test
    public void shouldUpdateNicknamePositionAndScore() {
        Player p = new Player("Bob");
        p.setNickname("Robert");
        p.setX(3);
        p.setY(4);
        p.setScore(42);
        assertEquals("Robert", p.getNickname());
        assertEquals(3, p.getX());
        assertEquals(4, p.getY());
        assertEquals(42, p.getScore());
    }
}
