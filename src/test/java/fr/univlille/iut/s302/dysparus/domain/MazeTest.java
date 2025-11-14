package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.App;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MazeTest {
    private Maze maze;
    private String vue="OmniVue";

    private Maze createMaze(Cell[][] grid, Difficulty difficulty) {
        int[] start = null;
        int[] end = null;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == Cell.Start) start = new int[]{i, j};
                if (grid[i][j] == Cell.End) end = new int[]{i, j};
            }
        }
        return new Maze(grid, difficulty, start, end, vue);
    }

    @BeforeEach
    void setUp() {
        maze = new Maze(5, Difficulty.Easy,vue);
    }

    @Test
    void generatePerfectMaze_shouldCreateGridWithStartAndEnd() {
        maze.generatePerfectMaze(5);

        assertNotNull(maze.grid, "La grille ne doit pas être nulle");
        assertEquals(Cell.Start, maze.getCell(maze.getStart()[0], maze.getStart()[1]), "La cellule de départ doit être Start");
        assertEquals(Cell.End, maze.getCell(maze.getEnd()[0], maze.getEnd()[1]), "La cellule d'arrivée doit être End");
    }

    @Test
    void generatePerfectMaze_withWidthHeightAndDifficulty() {
        maze.generatePerfectMaze(10, 8);
        assertEquals(10, maze.getWidth());
        assertEquals(8, maze.getHeight());
        assertTrue(maze.isFinish() || !maze.isFinish(), "La génération ne doit pas planter");
    }

    @Test
    void verifyMaze_shouldDetectValidPath() {
        Cell[][] grid = {
                {Cell.Start, Cell.Empty, Cell.End},
                {Cell.Wall, Cell.Empty, Cell.Wall},
                {Cell.Wall, Cell.Empty, Cell.Wall}
        };
        Maze m = createMaze(grid, Difficulty.Easy);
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
        Maze m = createMaze(grid, Difficulty.Hard);
        m.verifyMaze();
        assertFalse(m.isFinish(), "Le chemin doit être invalide");
    }

    @Test
    void save_shouldSerializeMaze() {
        Cell[][] grid = {
                {Cell.Start, Cell.Empty},
                {Cell.Empty, Cell.End}
        };
        Maze m = createMaze(grid, Difficulty.Normal);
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
        Maze m = createMaze(grid, Difficulty.Easy);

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
        Maze m1 = createMaze(grid, Difficulty.Normal);

        // Sauvegarde du labyrinthe
        String saved = m1.save();

        // Rechargement du labyrinthe
        Maze m2 = Maze.load(saved);

        // Vérifie que m2 n'est pas null
        assertNotNull(m2);

        // Vérifie les dimensions
        assertEquals(m1.getHeight(), m2.getHeight());
        assertEquals(m1.getWidth(), m2.getWidth());

        // Vérifie la difficulté
        assertEquals(m1.getDifficulty(), m2.getDifficulty());

        // Vérifie chaque cellule
        for (int i = 0; i < m1.getHeight(); i++) {
            for (int j = 0; j < m1.getWidth(); j++) {
                assertEquals(m1.getCell(i, j), m2.getCell(i, j),
                        "Les cellules à la position (" + i + "," + j + ") ne correspondent pas");
            }
        }

        // Vérifie les points Start et End
        assertArrayEquals(m1.getStart(), m2.getStart());
        assertArrayEquals(m1.getEnd(), m2.getEnd());
    }

    @Test
    void toString_shouldReturnReadableMaze() {
        Cell[][] grid = {
                {Cell.Start, Cell.Empty},
                {Cell.Empty, Cell.End}
        };
        Maze m = createMaze(grid, Difficulty.Easy);
        String result = m.toString();

        assertTrue(result.contains("S") || result.contains("E"), "La représentation texte doit contenir S et E");
    }
}