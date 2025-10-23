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
    public void getCurentMaze() {return currentMaze;}//generate by intelleJ

}
