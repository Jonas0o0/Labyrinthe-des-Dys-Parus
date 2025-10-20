package fr.univlille.iut.s302.dysparus.domain;

public class Player {
    private String nickname;
    private static int countId = 0;
    private final int id;
    private int y;
    private int x;
    private Maze currentMaze;

    public Player(String nickname) {
        this.nickname = nickname;
        this.id = countId++;
        this.x = 0;
        this.y = 0;
    }

    public void setCurrentMaze(Maze newCurrentMazer){this.currentMaze=newCurrentMazer;}
    public String getNickname() {return nickname;}//generate by intelleJ
    public void setNickname(String nickname) {this.nickname = nickname;}//generate by intelleJ
    public int getId() {return id;}//generate by intelleJ
    public int getY() {return y;}//generate by intelleJ
    public void setY(int y) {this.y = y;}//generate by intelleJ
    public int getX() {return x;}//generate by intelleJ
    public void setX(int x) {this.x = x;}//generate by intelleJ

    public boolean equals(Object object) { //generate by intelleJ
        if (object == null || getClass() != object.getClass()) return false;
        if (!super.equals(object)) return false;
        Player player = (Player) object;
        return id == player.id && y == player.y && x == player.x && java.util.Objects.equals(nickname, player.nickname);
    }

    public int hashCode() { //generate by intelleJ
        return Objects.hash(super.hashCode(), nickname, id, y, x);
    }
}
