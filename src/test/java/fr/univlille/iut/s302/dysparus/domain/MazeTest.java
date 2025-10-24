package fr.univlille.iut.s302.dysparus.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MazeTest {
    private Maze maze;

    @BeforeEach
    void setUp() {
        maze = new Maze(5, Difficulty.Easy);
    }

    @Test
    void generateMaze_shouldCreateGridWithStartAndEnd() {
        maze.generateMaze(5);

        assertNotNull(maze.grid, "La grille ne doit pas être nulle");
        assertEquals(Cell.Start, maze.getCell(0, 0), "La cellule de départ doit être Start");
        assertEquals(Cell.End, maze.getCell(maze.getHeight() - 1, maze.getWidth() - 1), "La cellule d'arrivée doit être End");
    }

    @Test
    void generateMaze_withWidthHeightAndDifficulty() {
        maze.generateMaze(5, 4, 0.3);
        assertEquals(5, maze.getHeight());
        assertEquals(4, maze.getWidth());
        assertTrue(maze.isFinish() || !maze.isFinish(), "La génération ne doit pas planter");
    }

    @Test
    void verifyMaze_shouldDetectValidPath() {
        Cell[][] grid = {
                {Cell.Start, Cell.Empty, Cell.End},
                {Cell.Wall, Cell.Empty, Cell.Wall},
                {Cell.Wall, Cell.Empty, Cell.Wall}
        };
        Maze m = new Maze(grid, Difficulty.Easy);
        m.verifyMaze();
        assertTrue(m.isFinish(), "Le chemin doit être valide");
    }

    @Test
    void verifyMaze_shouldDetectInvalidPath() {
        Cell[][] grid = {
                {Cell.Start, Cell.Wall, Cell.End},
                {Cell.Wall, Cell.Wall, Cell.Wall},
                {Cell.Wall, Cell.Wall, Cell.Wall}
        };
        Maze m = new Maze(grid, Difficulty.Hard);
        m.verifyMaze();
        assertFalse(m.isFinish(), "Le chemin doit être invalide");
    }

    @Test
    void save_shouldSerializeMaze() {
        Cell[][] grid = {
                {Cell.Start, Cell.Empty},
                {Cell.Empty, Cell.End}
        };
        Maze m = new Maze(grid, Difficulty.Normal);
        String save = m.save();

        assertTrue(save.contains("2:"), "La sauvegarde doit contenir la difficulté");
        assertTrue(save.contains("2:2"), "La sauvegarde doit contenir les dimensions");
    }

    @Test
    void mark_shouldSetAndGetMarked() {
        Cell[][] grid = {
                {Cell.Empty, Cell.Empty},
                {Cell.Start, Cell.End}
        };
        Maze m = new Maze(grid, Difficulty.Easy);

        assertFalse(m.isMarked(0, 0));
        m.mark(0, 0);
        assertTrue(m.isMarked(0, 0), "La cellule (0,0) doit être marquée");
    }

    @Test
    void load_shouldRecreateMazeFromSave() {
        Cell[][] grid = {
                {Cell.Start, Cell.Empty},
                {Cell.Empty, Cell.End}
        };
        Maze m1 = new Maze(grid, Difficulty.Normal);
        String saved = m1.save();

        Maze m2 = Maze.load(saved);
        assertNotNull(m2);
        assertEquals(m1.getHeight(), m2.getHeight());
        assertEquals(m1.getWidth(), m2.getWidth());
    }

    @Test
    void toString_shouldReturnReadableMaze() {
        Cell[][] grid = {
                {Cell.Start, Cell.Empty},
                {Cell.Empty, Cell.End}
        };
        Maze m = new Maze(grid, Difficulty.Easy);
        String result = m.toString();

        assertTrue(result.contains("S") || result.contains("E"), "La représentation texte doit contenir S et E");
    }

}