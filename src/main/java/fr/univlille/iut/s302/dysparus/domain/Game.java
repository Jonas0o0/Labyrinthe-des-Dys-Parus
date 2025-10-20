package fr.univlille.iut.s302.dysparus.domain;

public class Game {
    private Maze mazeLibre;
    private ArryaList<Stage> stages;
    private Player player;

    public void move(Direction direction) { //
        int[] currentPlayerCell = new int[]{player.getx(), player.gety()}; // prend position courrante du joueur
        int[] directionWant = new int[]{ // calcule la position ou le joueur veut aller
                currentPlayerCell[0] + direction.getDir()[0],
                currentPlayerCell[1] - direction.getDir()[1]
        };
        Maze current = this.player.getCurrentMaze(); // recupere le maze courant du joueur
        if (!current.isWall(directionWant[0], directionWant[1])) {
            player.setX(directionWant[0]);
            player.setY(directionWant[1]);
        }
    }

    save(){

    }
    load(){

    }
}
