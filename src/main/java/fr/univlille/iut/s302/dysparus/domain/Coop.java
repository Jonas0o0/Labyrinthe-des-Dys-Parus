package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.network.Guest;
import fr.univlille.iut.s302.dysparus.network.Host;
import fr.univlille.iut.s302.dysparus.network.Network;
import fr.univlille.iut.s302.dysparus.utils.Request;

public class Coop extends AbstractModele<Coop> {
    Player[] players;
    Maze currentMaze;
    boolean host;
    private Network network;
    private int score;
    private boolean load;

    public Coop(boolean host) {
        this.players = new Player[2];
        this.host = host;
        this.score = 0;
        this.load = false;
        if (host) {
            this.network = new Host(this);
        }else {
            this.network = new Guest(this);
        }
        this.setPlayers(new Player[]{new Player("bili"), new Player("bop")});
    }

    public Network getNetwork(){
        return this.network;
    }

    public boolean getLoad(){
        return this.load;
    }

    public void setLoad(boolean load){
        this.load = load;
    }

    public int getScore() {
        return score;
    }

    public void setHost(boolean host) {
        this.host = host;
    }

    public boolean isHost() {
        return host;
    }

    public void setPlayers(Player[] player) {
        this.players = player;
    }

    public void setPlayer(Player player, int n) {
        this.players[n] = player;
    }

    public Player[] getPlayers() {
        return players;
    }

    public Player getPlayer(int n) {
        return players[n];
    }

    public Player getPlayer() {
        return players[this.host ? 0 : 1];
    }

    @Override
    protected Coop getThis() {
        return this;
    }

    @Override
    public void setCurrent(Maze maze) {
        this.currentMaze = maze;
    }

    @Override
    public Maze getCurrentMaze() {
        return currentMaze;
    }

    @Override
    public void move(Direction direction) {
        Player currentPlayer;
        if (host) {
            currentPlayer = this.players[0];
        } else {
            currentPlayer = this.players[1];
        }
        int[] currentPlayerCell = new int[]{currentPlayer.getX(), currentPlayer.getY()};
        int[] orientation = new int[]{
                currentPlayerCell[0] + direction.getDir()[0],
                currentPlayerCell[1] + direction.getDir()[1]
        };

        Maze current = this.getCurrentMaze();
        int[] end = current.getEnd();
        if (orientation[0] >= 0 && orientation[0] < current.getHeight()
                && orientation[1] >= 0 && orientation[1] < current.getWidth()) {
            if (!current.getMazecomplet()) {
                if (!current.isWall(orientation[0], orientation[1])) {
                    currentPlayer.setX(orientation[0]);
                    currentPlayer.setY(orientation[1]);
                    this.network.envoyer(Request.toString(currentPlayer, this.host ? 0 : 1));
                    currentPlayer.setScore(currentPlayer.getScore() + 1);
                    System.out.println(end);
                    if (currentPlayer.getX() == end[0] && currentPlayer.getY() == end[1]) {
                        current.setMazecomplet(true);
                        currentPlayer.setScore(currentPlayer.getScore() + (int) current.difficulty.getDif() - 20);
                    }

                }
            }
            this.notifyAbobserver();
        }
    }

    public void refreshPosition(int[] i) {
        int n;
        if (host) {
            n = 1;
        } else {
            n = 0;
        }
        this.players[n].setX(i[0]);
        this.players[n].setY(i[1]);
    }

    public void startCoop() {
        Maze maze = new Maze(5, Difficulty.Normal,"OmniVue");
//      maze.genCoopMaze();
        maze.generatePerfectMaze(20,35);
        this.setCurrent(maze);
        int[] pos = this.currentMaze.getStart();
        Player[] players = this.getPlayers();
        players[0].setX(pos[0]);
        players[0].setY(pos[1]);
        players[1].setX(pos[0]);
        players[1].setY(pos[1]);
    }

}


