package fr.univlille.iut.s302.dysparus.domain;

public class Coop extends AbstractModele<Coop> {
    Player[] player;
    Maze currentMaze;


    public Coop(Maze maze, Player[] player) {
        this.currentMaze = maze;
        this.player = player;
    }

    public void setPlayers(Player[] player) {
        this.player = player;
    }

    public void setPlayer(Player player, int n) {
        this.player[n] = player;
    }

    public Player[] getPlayer() {
        return player;
    }

    @Override
    protected Coop getThis() {
        return this;
    }

    @Override
    public void setCurrent(Maze maze) {

    }

    @Override
    public Maze getCurrentMaze() {
        return currentMaze;
    }

    @Override
    public void move(Direction direction) {
    }

    public void refreshPosition(int x, int y, int n) {
        this.player[n].setX(x);
        this.player[n].setY(y);
    }

    public void sendWhoPlayer(Player player) {
        for (int i = 0; i < this.player.length; i++) {
            if (this.player[i] == player) {
                refreshPosition(player.getX(), player.getY(), i);
                break;
            }
        }
    }

    public boolean isThereWinner() {
        int[] end = this.currentMaze.getEnd();
        for (Player p : player) {
            int[] pos = {p.getX(), p.getY()};
            if (pos[0] == end[0] && pos[1] == end[1]) {
                return true;
            }
        }
        return false;
    }

    public int[] receveidStringtoCoords(String msg) {
        String[] parts = msg.split(",");
        int x = Integer.parseInt(parts[0]);
        int y = Integer.parseInt(parts[1]);
        return new int[]{x, y};
    }
    public String sendMessage(String nickname) {
        for (Player p : player) {
            if (p.getNickname().equals(nickname)) {
                String msg= p.getX() + "," + p.getY();
                return msg;
            }
        }
        return null;
    }
}
