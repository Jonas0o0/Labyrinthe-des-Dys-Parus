package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.domain.maze.Maze;
import fr.univlille.iut.s302.dysparus.domain.maze.TestMaze;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {

    private TestMaze createMazeFromStringArray(String[] layout) {
        int height = layout.length;
        int width = layout[0].length();
        TestMaze maze = new TestMaze(height, width, Difficulty.Easy, "OmniVue");
        Cell[][] grid = new Cell[height][width];
        int[] start = null;
        int[] end = null;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                char c = layout[row].charAt(col);
                switch (c) {
                    case '#':
                        grid[row][col] = Cell.Wall;
                        break;
                    case 'S':
                        grid[row][col] = Cell.Start;
                        start = new int[]{row, col};
                        break;
                    case 'E':
                        grid[row][col] = Cell.End;
                        end = new int[]{row, col};
                        break;
                    default:
                        grid[row][col] = Cell.Empty;
                        break;
                }
            }
        }
        maze.setGrid(grid);
        maze.setStart(start);
        maze.setEnd(end);
        return maze;
    }


    @Test
    public void shouldCreatePlayerWithDefaults() {
        Player p = new Player("Alice");
        assertEquals("Alice", p.getNickname());
        assertEquals(1, p.getX());
        assertEquals(1, p.getY());
        assertEquals(0, p.getScore());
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

    @Test
    public void move_shouldUpdatePlayerPosition() {
        String[] layout = {"S "};
        Maze maze = createMazeFromStringArray(layout);
        Player p = new Player("Charlie");
        p.setX(0);
        p.setY(0);

        boolean hasMoved = p.move(Direction.DROITE, maze);

        assertTrue(hasMoved);
        assertEquals(1, p.getX());
        assertEquals(0, p.getY());
    }

    @Test
    public void move_shouldNotMoveIntoWall() {
        String[] layout = {
                "S#E"
        };
        Maze maze = createMazeFromStringArray(layout);
        Player p = new Player("Test");
        p.setX(0);
        p.setY(0);

        boolean hasMoved = p.move(Direction.DROITE, maze);

        assertFalse(hasMoved);
        assertEquals(0, p.getX());
    }

    @Test
    public void move_shouldNotMoveOutsideBounds() {
        String[] layout = {
                "S"
        };
        Maze maze = createMazeFromStringArray(layout);
        Player p = new Player("Test");
        p.setX(0);
        p.setY(0);

        boolean hasMoved = p.move(Direction.GAUCHE, maze);

        assertFalse(hasMoved);
        assertEquals(0, p.getX());
    }

    @Test
    public void move_shouldReachEnd() {
        String[] layout = {
                "SE"
        };
        Maze maze = createMazeFromStringArray(layout);
        Player p = new Player("Test");
        p.setX(0);
        p.setY(0);

        boolean hasReachedEnd = p.move(Direction.DROITE, maze);

        assertTrue(hasReachedEnd);
        assertTrue(maze.isCompleted());
    }

    @Test
    public void markCell_shouldMarkSurroundingCells() {
        Player p = new Player("David");
        Maze maze = new TestMaze(10, 10, Difficulty.Easy, "OmniVue");
        p.setX(5);
        p.setY(5);

        p.markCell(maze);

        for (int row = -1; row <= 1; row++) {
            for (int col = -1; col <= 1; col++) {
                assertTrue(maze.isMarked(5 + row, 5 + col));
            }
        }
    }
}
