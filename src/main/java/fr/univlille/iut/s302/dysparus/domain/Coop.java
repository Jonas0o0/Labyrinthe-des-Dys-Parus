package fr.univlille.iut.s302.dysparus.domain;

import fr.univlille.iut.s302.dysparus.netwok.Host;
import fr.univlille.iut.s302.dysparus.netwok.Network;

public class Coop extends AbstractModele<Coop> {
    Player[] players;
    Maze currentMaze;
    boolean Host;
    private Network network;


    public Coop(boolean host, Network network) {
        this.players = new Player[2];
        this.network = network;
        if (network instanceof Host) {
            this.Host = true;
        }
    }

    public void setHost(boolean host) {
        Host = host;
    }

    public boolean isHost() {
        return Host;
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
        if (Host) {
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
                    //network.envoyer(coordtoMessage());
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
        if (Host) {
            n = 1;
        } else {
            n = 0;
        }
        this.players[n].setX(i[0]);
        this.players[n].setY(i[1]);
    }

    public int[] receveidStringtoCoords(String msg) {
        String[] parts = msg.split(":");
        int x = Integer.parseInt(parts[0]);
        int y = Integer.parseInt(parts[1]);
        return new int[]{x, y};
    }


    public void startCoop() {
//        Maze maze = new Maze();
//        maze.genCoopMaze();
        setPlayers(new Player[]{new Player("bili"), new Player("bop")});
    }

}


